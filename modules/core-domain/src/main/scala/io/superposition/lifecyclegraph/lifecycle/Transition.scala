package io.superposition.lifecyclegraph.lifecycle

import io.superposition.lifecyclegraph.event.DomainEvent
import io.superposition.lifecyclegraph.snapshot.SnapshotState
import io.superposition.lifecyclegraph.snapshot.EntitySnapshot
import io.superposition.lifecyclegraph.event.EventEnvelope

/**
 * Named lifecycle state change triggered by an event.
 *
 * A transition has two pure parts: a predicate deciding whether it applies to the current snapshot
 * and incoming event, and an action producing the next snapshot plus graph mutations. Creation is
 * modeled as a normal transition whose current snapshot is absent.
 */
final case class Transition[
    Id,
    State <: SnapshotState[Id],
    Event <: DomainEvent[Id]
](
    name: TransitionName,
    when: EventPredicate[Id, State, Event],
    apply: TransitionAction[Id, State, Event]
):
  /**
   * Returns true when this transition is eligible for the supplied lifecycle input.
   */
  def matches(
      current: Option[EntitySnapshot[Id, State, Event]],
      event: EventEnvelope[Id, State, Event]
  ): Boolean =
    when(current, event)

/**
 * Pure predicate used to decide whether a transition can handle an event in the current state.
 */
type EventPredicate[Id, State <: SnapshotState[Id], Event <: DomainEvent[Id]] =
  (Option[EntitySnapshot[Id, State, Event]], EventEnvelope[Id, State, Event]) => Boolean

/**
 * Pure transition function that materializes the next snapshot and transition-local graph changes.
 */
type TransitionAction[Id, State <: SnapshotState[Id], Event <: DomainEvent[Id]] =
  (Option[EntitySnapshot[Id, State, Event]], EventEnvelope[Id, State, Event]) => TransitionResult[
    Id,
    State,
    Event
  ]
