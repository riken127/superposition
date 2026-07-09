package io.superposition.lifecyclegraph.lifecycle

import io.superposition.lifecyclegraph.event.DomainEvent
import io.superposition.lifecyclegraph.event.EventEnvelope
import io.superposition.lifecyclegraph.graph.GraphMutation
import io.superposition.lifecyclegraph.identity.SnapshotVersion
import io.superposition.lifecyclegraph.snapshot.EntitySnapshot
import io.superposition.lifecyclegraph.snapshot.SnapshotState

/**
 * Extension points around pure lifecycle transition execution.
 *
 * Policies handle rules that are common to a lifecycle but should not be baked into every
 * transition, such as optimistic version checks, guard validation, authorization-like domain
 * constraints, and graph projection.
 */
trait LifecyclePolicy[
    Id,
    State <: SnapshotState[Id],
    Event <: DomainEvent[Id]
]:
  /**
   * Validates whether an incoming event may be considered for transition matching.
   *
   * This runs before a transition action is selected. Implementations should keep validation pure
   * and deterministic.
   */
  def validate(
      current: Option[EntitySnapshot[Id, State, Event]],
      event: EventEnvelope[Id, State, Event]
  ): Either[LifecycleError, Unit]

  /**
   * Produces graph mutations that apply across the lifecycle after a transition succeeds.
   *
   * Transition-specific graph changes can still be returned by the transition action itself. This
   * hook is for reusable projection behavior shared by all transitions in a lifecycle.
   */
  def projectGraph(
      previous: Option[EntitySnapshot[Id, State, Event]],
      result: TransitionResult[Id, State, Event]
  ): Vector[GraphMutation]

object LifecyclePolicy:
  /**
   * Default policy for ordinary lifecycle execution.
   *
   * It enforces sequential snapshot versions and emits no graph mutations. Domain modules can
   * provide richer policies when they need additional guards or shared projections.
   */
  def default[Id, State <: SnapshotState[Id], Event <: DomainEvent[Id]]
      : LifecyclePolicy[Id, State, Event] =
    new LifecyclePolicy[Id, State, Event]:
      override def validate(
          current: Option[EntitySnapshot[Id, State, Event]],
          event: EventEnvelope[Id, State, Event]
      ): Either[LifecycleError, Unit] =
        val expectedVersion = current.fold(SnapshotVersion.First)(_.version.next)

        if event.version == expectedVersion then Right(())
        else Left(LifecycleError.StaleEventVersion(expectedVersion, event.version))

      override def projectGraph(
          previous: Option[EntitySnapshot[Id, State, Event]],
          result: TransitionResult[Id, State, Event]
      ): Vector[GraphMutation] =
        Vector.empty
