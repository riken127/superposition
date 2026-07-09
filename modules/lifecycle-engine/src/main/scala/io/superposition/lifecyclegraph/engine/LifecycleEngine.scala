package io.superposition.lifecyclegraph.engine

import io.superposition.lifecyclegraph.graph.GraphEntityId
import io.superposition.lifecyclegraph.graph.GraphEntityRef
import io.superposition.lifecyclegraph.graph.GraphMutation
import io.superposition.lifecyclegraph.graph.GraphMutationBatch
import io.superposition.lifecyclegraph.graph.GraphProperties
import io.superposition.lifecyclegraph.graph.GraphValue
import io.superposition.lifecyclegraph.identity.EntityKindName

final case class LifecycleDefinition(
    entityType: EntityType,
    initialState: String,
    transitions: Vector[Transition]
):
  def transitionFor(event: LifecycleEvent, current: Option[Snapshot]): Option[Transition] =
    transitions.find(_.matches(event.eventType, current.map(_.lifecycleState)))

final case class Transition(
    name: String,
    eventType: String,
    fromState: Option[String],
    toState: String,
    nodeLabels: Set[String] = Set.empty
):
  def matches(incomingEventType: String, currentState: Option[String]): Boolean =
    eventType == incomingEventType && fromState == currentState

trait LifecycleEngine:
  def apply(
      definition: LifecycleDefinition,
      event: LifecycleEvent,
      current: Option[Snapshot]
  ): Either[LifecycleError, LifecycleResult]

final class DefaultLifecycleEngine extends LifecycleEngine:
  override def apply(
      definition: LifecycleDefinition,
      event: LifecycleEvent,
      current: Option[Snapshot]
  ): Either[LifecycleError, LifecycleResult] =
    if event.entityType != definition.entityType then
      Left(
        LifecycleError.EntityTypeMismatch(
          expected = definition.entityType,
          actual = event.entityType
        )
      )
    else
      definition.transitionFor(event, current) match
        case Some(transition) =>
          Right(buildResult(event, current, transition))
        case None =>
          Left(
            LifecycleError.InvalidTransition(
              eventType = event.eventType,
              currentState = current.map(_.lifecycleState)
            )
          )

  private def buildResult(
      event: LifecycleEvent,
      current: Option[Snapshot],
      transition: Transition
  ): LifecycleResult =
    val snapshot = Snapshot(
      entityId = event.entityId,
      entityType = event.entityType,
      lifecycleState = transition.toState,
      attributes = current.fold(Map.empty[String, String])(_.attributes) ++ event.payload,
      version = current.fold(1L)(_.version + 1L),
      updatedAt = event.provenance.observedAt
    )
    val nodeRef = GraphEntityRef(
      kind = EntityKindName.unsafe(event.entityType.value),
      id = GraphEntityId.unsafe(event.entityId.value)
    )
    val properties = GraphProperties(
      snapshot.attributes.view.mapValues(GraphValue.Text.apply).toMap +
        ("lifecycleState" -> GraphValue.Text(snapshot.lifecycleState)) +
        ("labels" -> GraphValue.Text((transition.nodeLabels + event.entityType.value).toVector.sorted.mkString(",")))
    )

    LifecycleResult(
      snapshot = snapshot,
      graphMutations = GraphMutationBatch(Vector(GraphMutation.UpsertNode(nodeRef, properties))),
      processedEvent = ProcessedEvent(event, snapshot)
    )

final case class LifecycleResult(
    snapshot: Snapshot,
    graphMutations: GraphMutationBatch,
    processedEvent: ProcessedEvent
)

enum LifecycleError:
  case EntityTypeMismatch(expected: EntityType, actual: EntityType)
  case InvalidTransition(eventType: String, currentState: Option[String])
