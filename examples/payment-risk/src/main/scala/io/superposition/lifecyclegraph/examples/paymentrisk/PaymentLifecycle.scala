package io.superposition.lifecyclegraph.examples.paymentrisk

import io.superposition.lifecyclegraph.engine.Actor
import io.superposition.lifecyclegraph.engine.CorrelationId
import io.superposition.lifecyclegraph.engine.EntityId
import io.superposition.lifecyclegraph.engine.EntityType
import io.superposition.lifecyclegraph.engine.EventId
import io.superposition.lifecyclegraph.engine.LifecycleEvent
import io.superposition.lifecyclegraph.engine.Provenance
import io.superposition.lifecyclegraph.engine.LifecycleDefinition
import io.superposition.lifecyclegraph.engine.Transition

import java.time.Instant

sealed trait PaymentEvent:
  def eventType: String
  def payload: Map[String, String]

final case class PaymentCreated(amount: String, currency: String) extends PaymentEvent:
  override val eventType: String =
    "PaymentCreated"

  override val payload: Map[String, String] =
    Map("amount" -> amount, "currency" -> currency)

case object PaymentAuthorised extends PaymentEvent:
  override val eventType: String =
    "PaymentAuthorised"

  override val payload: Map[String, String] =
    Map.empty

case object PaymentCaptured extends PaymentEvent:
  override val eventType: String =
    "PaymentCaptured"

  override val payload: Map[String, String] =
    Map.empty

final case class PaymentFailed(reason: String) extends PaymentEvent:
  override val eventType: String =
    "PaymentFailed"

  override val payload: Map[String, String] =
    Map("failureReason" -> reason)

object PaymentLifecycle {
  val paymentType: EntityType =
    EntityType("payment")

  val definition: LifecycleDefinition =
    LifecycleDefinition(
      entityType = paymentType,
      initialState = "New",
      transitions = Vector(
        Transition(
          name = "create-payment",
          eventType = "PaymentCreated",
          fromState = None,
          toState = "Created",
          nodeLabels = Set("Payment")
        ),
        Transition(
          name = "authorise-payment",
          eventType = "PaymentAuthorised",
          fromState = Some("Created"),
          toState = "Authorised",
          nodeLabels = Set("Payment")
        ),
        Transition(
          name = "capture-payment",
          eventType = "PaymentCaptured",
          fromState = Some("Authorised"),
          toState = "Captured",
          nodeLabels = Set("Payment")
        ),
        Transition(
          name = "fail-payment",
          eventType = "PaymentFailed",
          fromState = Some("Created"),
          toState = "Failed",
          nodeLabels = Set("Payment")
        )
      )
    )

  def lifecycleEvent(
      paymentId: EntityId,
      eventId: EventId,
      event: PaymentEvent,
      observedAt: Instant
  ): LifecycleEvent =
    LifecycleEvent(
      id = eventId,
      entityId = paymentId,
      entityType = paymentType,
      eventType = event.eventType,
      payload = event.payload,
      provenance = Provenance(
        correlationId = CorrelationId(s"correlation-${eventId.value}"),
        causationId = None,
        actor = Actor("payment-risk-example"),
        observedAt = observedAt
      )
    )
}
