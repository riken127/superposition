package io.superposition.lifecyclegraph.lifecycle

import io.superposition.lifecyclegraph.identity.EntityKind
import io.superposition.lifecyclegraph.event.EventEnvelope
import io.superposition.lifecyclegraph.snapshot.EntitySnapshot
import io.superposition.lifecyclegraph.snapshot.SnapshotState
import io.superposition.lifecyclegraph.event.DomainEvent

/**
 * Complete typed lifecycle contract for one entity kind.
 *
 * A lifecycle binds an entity kind to the transitions that can evolve its snapshots. It is pure:
 * callers provide the current snapshot and incoming event explicitly, and execution returns either a
 * lifecycle error or a transition result.
 */
final case class Lifecycle[
    Id,
    State <: SnapshotState[Id],
    Event <: DomainEvent[Id]
](
    kind: EntityKind[Id, State, Event],
    transitions: Vector[Transition[Id, State, Event]],
    policy: LifecyclePolicy[Id, State, Event] = LifecyclePolicy.default[Id, State, Event]
):
  /**
   * Validates and applies the transition selected for the incoming event.
   */
  def apply(
      current: Option[EntitySnapshot[Id, State, Event]],
      event: EventEnvelope[Id, State, Event]
  ): Either[LifecycleError, TransitionResult[Id, State, Event]] =
    val eventSubject = LifecycleSubjectRef.fromEntityRef(event.subject)

    if event.subject.kind.name != kind.name then
      Left(LifecycleError.EntityKindMismatch(kind.name, event.subject.kind.name))
    else
      current.map(snapshot => LifecycleSubjectRef.fromEntityRef(snapshot.subject)) match
        case Some(snapshotSubject) if snapshotSubject != eventSubject =>
          Left(
            LifecycleError.EntitySubjectMismatch(
              expected = snapshotSubject,
              actual = eventSubject
            )
          )

        case _ =>
          for
            _ <- policy.validate(current, event)
            transition <- transitionFor(current, event).toRight(
              LifecycleError.InvalidTransition(event.metadata.eventId, current.map(_.version))
            )
            transitionResult = transition.apply(current, event)
            policyMutations = policy.projectGraph(current, transitionResult)
          yield transitionResult ++ policyMutations

  /**
   * Finds the first transition whose predicate accepts the current snapshot and event.
   */
  def transitionFor(
      current: Option[EntitySnapshot[Id, State, Event]],
      event: EventEnvelope[Id, State, Event]
  ): Option[Transition[Id, State, Event]] =
    transitions.find(_.matches(current, event))
