package io.superposition.lifecyclegraph

import io.superposition.lifecyclegraph.event.*
import io.superposition.lifecyclegraph.graph.*
import io.superposition.lifecyclegraph.identity.*
import io.superposition.lifecyclegraph.lifecycle.*
import io.superposition.lifecyclegraph.snapshot.*
import io.superposition.lifecyclegraph.validation.*

import java.time.Instant

class CoreDomainSuite extends munit.FunSuite:
  private final case class OrderId(value: String)

  private given EntityIdCodec[OrderId] with
    override type Reason = CommonValidationReason

    override def render(id: OrderId): String =
      id.value

    override def parse(value: String): CommonValidationResult[OrderId] =
      StringValue.from(value, FieldPath.unsafe("order.id"), 128)(OrderId.apply)

  private sealed trait OrderEvent extends DomainEvent[OrderId]
  private final case class OrderCreated(customer: GraphEntityRef) extends OrderEvent
  private final case class OrderPaid(amount: Long) extends OrderEvent

  private final case class OrderState(status: String, amount: Option[Long])
      extends SnapshotState[OrderId]

  private object OrderKind extends EntityKind[OrderId, OrderState, OrderEvent]:
    override val name: EntityKindName =
      EntityKindName.unsafe("order")

  private final case class CustomerId(value: String)
  private sealed trait CustomerEvent extends DomainEvent[CustomerId]
  private final case class CustomerCreated() extends CustomerEvent

  private val CreatedAt = Instant.parse("2026-07-09T18:00:00Z")
  private val UpdatedAt = Instant.parse("2026-07-09T18:05:00Z")

  private val CustomerRef =
    GraphEntityRef(
      kind = EntityKindName.unsafe("customer"),
      id = GraphEntityId.unsafe("customer-1")
    )

  private val BelongsToCustomer =
    LinkDefinition(
      relationType = RelationType.unsafe("BELONGS_TO_CUSTOMER"),
      source = EntityKindName.unsafe("order"),
      target = EntityKindName.unsafe("customer"),
      cardinality = LinkCardinality.ManyToOne,
      required = true
    )

  private val OrderSubject =
    EntityRef(OrderKind, OrderId("order-1"))

  private def metadata(eventId: String, observedAt: Instant): EventMetadata =
    EventMetadata(
      eventId = EventId.unsafe(eventId),
      correlationId = CorrelationId.unsafe("checkout-1"),
      causationId = None,
      actor = Some(EventActor.unsafe("checkout-api")),
      observedAt = observedAt
    )

  private def envelope(
      event: OrderEvent,
      version: SnapshotVersion,
      eventId: String,
      observedAt: Instant
  ): EventEnvelope[OrderId, OrderState, OrderEvent] =
    EventEnvelope(
      subject = OrderSubject,
      payload = event,
      version = version,
      metadata = metadata(eventId, observedAt)
    )

  private def snapshot(
      state: OrderState,
      version: SnapshotVersion,
      event: EventEnvelope[OrderId, OrderState, OrderEvent],
      createdAt: Instant = CreatedAt
  ): EntitySnapshot[OrderId, OrderState, OrderEvent] =
    EntitySnapshot(
      subject = event.subject,
      state = state,
      version = version,
      metadata = SnapshotMetadata(
        createdAt = createdAt,
        updatedAt = event.metadata.observedAt,
        lastEventId = event.metadata.eventId,
        lastObservedAt = event.metadata.observedAt,
        lastCorrelationId = event.metadata.correlationId
      )
    )

  private val CreateOrder =
    Transition[OrderId, OrderState, OrderEvent](
      name = TransitionName.unsafe("create-order"),
      when = (current, event) =>
        current.isEmpty && event.payload.isInstanceOf[OrderCreated],
      apply = (_, event) =>
        val next = snapshot(OrderState("created", None), event.version, event)
        val link = event.payload match
          case OrderCreated(customer) =>
            Vector(
              GraphMutation.unsafeUpsertLink(
                from = GraphEntityRef.fromEntityRef(event.subject),
                to = customer,
                definition = BelongsToCustomer
              )
            )
          case OrderPaid(_) =>
            Vector.empty

        TransitionResult(
          snapshot = next,
          graphMutations = GraphMutation.UpsertNode(GraphEntityRef.fromEntityRef(event.subject)) +:
            link
        )
    )

  private val PayOrder =
    Transition[OrderId, OrderState, OrderEvent](
      name = TransitionName.unsafe("pay-order"),
      when = (current, event) =>
        current.exists(_.state.status == "created") && event.payload.isInstanceOf[OrderPaid],
      apply = (current, event) =>
        val amount = event.payload match
          case OrderPaid(value)   => value
          case OrderCreated(_)    => fail("pay-order transition received the wrong event")

        TransitionResult(
          snapshot = snapshot(
            state = OrderState("paid", Some(amount)),
            version = event.version,
            event = event,
            createdAt = current.fold(event.metadata.observedAt)(_.metadata.createdAt)
          ),
          graphMutations = Vector(
            GraphMutation.UpsertNode(
              ref = GraphEntityRef.fromEntityRef(event.subject),
              properties = GraphProperties(
                Map(
                  "status" -> GraphValue.Text("paid"),
                  "amount" -> GraphValue.LongNumber(amount)
                )
              )
            )
          )
        )
    )

  private val LifecycleUnderTest =
    Lifecycle[OrderId, OrderState, OrderEvent](
      kind = OrderKind,
      transitions = Vector(CreateOrder, PayOrder)
    )

  test("RelationType validates stable uppercase graph vocabulary"):
    assertEquals(RelationType.unsafe("BELONGS_TO_CUSTOMER").value, "BELONGS_TO_CUSTOMER")

    RelationType.from("belongs_to_customer") match
      case ValidationResult.Invalid(errors) =>
        assert(
          errors.values.contains(
            DomainError.InvalidValue(
              FieldPath.unsafe("graph.relationType"),
              CommonValidationReason.InvalidRelationType
            )
          )
        )
      case ValidationResult.Valid(value) =>
        fail(s"Expected invalid relation type, got ${value.value}")

  test("TransitionName validates stable lowercase transition slugs"):
    assertEquals(TransitionName.unsafe("create-order").value, "create-order")

    TransitionName.from("CreateOrder") match
      case ValidationResult.Invalid(errors) =>
        assert(
          errors.values.contains(
            DomainError.InvalidValue(
              FieldPath.unsafe("lifecycle.transition.name"),
              CommonValidationReason.InvalidTransitionName
            )
          )
        )
      case ValidationResult.Valid(value) =>
        fail(s"Expected invalid transition name, got ${value.value}")

  test("GraphEntityRef erases typed entity refs through the entity id codec"):
    val graphRef = GraphEntityRef.fromEntityRef(OrderSubject)

    assertEquals(graphRef.kind, EntityKindName.unsafe("order"))
    assertEquals(graphRef.id, GraphEntityId.unsafe("order-1"))

  test("LinkDefinition accepts only the declared source and target kinds"):
    val orderRef = GraphEntityRef.fromEntityRef(OrderSubject)

    assert(BelongsToCustomer.accepts(orderRef, CustomerRef))
    assert(!BelongsToCustomer.accepts(CustomerRef, orderRef))

  test("Lifecycle applies a creation transition and emits node and link mutations"):
    val event = envelope(
      event = OrderCreated(CustomerRef),
      version = SnapshotVersion.First,
      eventId = "event-1",
      observedAt = CreatedAt
    )

    val result = LifecycleUnderTest(None, event)

    assert(result.isRight)
    result.foreach { transitionResult =>
      assertEquals(transitionResult.snapshot.state, OrderState("created", None))
      assertEquals(transitionResult.snapshot.version, SnapshotVersion.First)
      assertEquals(transitionResult.graphMutations.size, 2)
      assert(
        transitionResult.graphMutations.contains(
          GraphMutation.unsafeUpsertLink(
            from = GraphEntityRef.fromEntityRef(OrderSubject),
            to = CustomerRef,
            definition = BelongsToCustomer
          )
        )
      )
    }

  test("GraphMutation validates link endpoints against the link definition"):
    val orderRef = GraphEntityRef.fromEntityRef(OrderSubject)

    val valid = GraphMutation.upsertLink(
      from = orderRef,
      to = CustomerRef,
      definition = BelongsToCustomer
    )
    val invalid = GraphMutation.upsertLink(
      from = CustomerRef,
      to = orderRef,
      definition = BelongsToCustomer
    )

    assert(valid.isRight)
    assertEquals(
      invalid,
      Left(
        GraphMutationError.LinkDefinitionMismatch(
          definition = BelongsToCustomer,
          from = CustomerRef,
          to = orderRef
        )
      )
    )

  test("Lifecycle applies a follow-up transition only from a matching snapshot"):
    val createEvent = envelope(
      event = OrderCreated(CustomerRef),
      version = SnapshotVersion.First,
      eventId = "event-1",
      observedAt = CreatedAt
    )
    val current = LifecycleUnderTest(None, createEvent).toOption.get.snapshot
    val payEvent = envelope(
      event = OrderPaid(5000L),
      version = SnapshotVersion.First.next,
      eventId = "event-2",
      observedAt = UpdatedAt
    )

    val result = LifecycleUnderTest(Some(current), payEvent)

    assert(result.isRight)
    result.foreach { transitionResult =>
      assertEquals(transitionResult.snapshot.state, OrderState("paid", Some(5000L)))
      assertEquals(transitionResult.snapshot.version, SnapshotVersion.First.next)
      assertEquals(transitionResult.snapshot.metadata.createdAt, CreatedAt)
      assertEquals(transitionResult.snapshot.metadata.updatedAt, UpdatedAt)
    }

  test("Lifecycle rejects stale event versions before transition execution"):
    val currentEvent = envelope(
      event = OrderCreated(CustomerRef),
      version = SnapshotVersion.First,
      eventId = "event-1",
      observedAt = CreatedAt
    )
    val current = LifecycleUnderTest(None, currentEvent).toOption.get.snapshot
    val staleEvent = envelope(
      event = OrderPaid(5000L),
      version = SnapshotVersion.First,
      eventId = "event-2",
      observedAt = UpdatedAt
    )

    val result = LifecycleUnderTest(Some(current), staleEvent)

    assertEquals(
      result,
      Left(LifecycleError.StaleEventVersion(SnapshotVersion.First.next, SnapshotVersion.First))
    )

  test("Lifecycle rejects events for a different entity than the current snapshot"):
    val currentEvent = envelope(
      event = OrderCreated(CustomerRef),
      version = SnapshotVersion.First,
      eventId = "event-1",
      observedAt = CreatedAt
    )
    val current = LifecycleUnderTest(None, currentEvent).toOption.get.snapshot
    val otherSubject = EntityRef(OrderKind, OrderId("order-2"))
    val otherEvent = EventEnvelope[OrderId, OrderState, OrderEvent](
      subject = otherSubject,
      payload = OrderPaid(5000L),
      version = SnapshotVersion.First.next,
      metadata = metadata("event-2", UpdatedAt)
    )

    val result = LifecycleUnderTest(Some(current), otherEvent)

    assertEquals(
      result,
      Left(
        LifecycleError.EntitySubjectMismatch(
          expected = LifecycleSubjectRef.fromEntityRef(OrderSubject),
          actual = LifecycleSubjectRef.fromEntityRef(otherSubject)
        )
      )
    )

  test("Lifecycle rejects first events that do not start at the first snapshot version"):
    val event = envelope(
      event = OrderCreated(CustomerRef),
      version = SnapshotVersion.First.next,
      eventId = "event-1",
      observedAt = CreatedAt
    )

    val result = LifecycleUnderTest(None, event)

    assertEquals(
      result,
      Left(LifecycleError.StaleEventVersion(SnapshotVersion.First, SnapshotVersion.First.next))
    )

  test("Lifecycle rejects events with no matching transition"):
    val event = envelope(
      event = OrderPaid(5000L),
      version = SnapshotVersion.First,
      eventId = "event-1",
      observedAt = CreatedAt
    )

    val result = LifecycleUnderTest(None, event)

    assertEquals(
      result,
      Left(LifecycleError.InvalidTransition(EventId.unsafe("event-1"), None))
    )

  test("LifecyclePolicy can append shared graph projections after transition success"):
    val projectedMutation = GraphMutation.UpsertNode(
      ref = GraphEntityRef.fromEntityRef(OrderSubject),
      properties = GraphProperties(Map("projected" -> GraphValue.Bool(true)))
    )

    val projectingPolicy = new LifecyclePolicy[OrderId, OrderState, OrderEvent]:
      override def validate(
          current: Option[EntitySnapshot[OrderId, OrderState, OrderEvent]],
          event: EventEnvelope[OrderId, OrderState, OrderEvent]
      ): Either[LifecycleError, Unit] =
        LifecyclePolicy.default[OrderId, OrderState, OrderEvent].validate(current, event)

      override def projectGraph(
          previous: Option[EntitySnapshot[OrderId, OrderState, OrderEvent]],
          result: TransitionResult[OrderId, OrderState, OrderEvent]
      ): Vector[GraphMutation] =
        Vector(projectedMutation)

    val lifecycle = Lifecycle[OrderId, OrderState, OrderEvent](
      kind = OrderKind,
      transitions = Vector(CreateOrder),
      policy = projectingPolicy
    )
    val event = envelope(
      event = OrderCreated(CustomerRef),
      version = SnapshotVersion.First,
      eventId = "event-1",
      observedAt = CreatedAt
    )

    val result = lifecycle(None, event).toOption.get

    assert(result.graphMutations.contains(projectedMutation))

  test("generic event type prevents mixing events from a different entity id"):
    val errors = compileErrors("""
      import io.superposition.lifecyclegraph.event.DomainEvent

      final case class PaymentId(value: String)
      final case class CustomerId(value: String)
      final case class CustomerCreated() extends DomainEvent[CustomerId]

      summon[CustomerCreated <:< DomainEvent[PaymentId]]
    """)

    assert(errors.nonEmpty)
