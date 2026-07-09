package io.superposition.lifecyclegraph.lifecycle

import io.superposition.lifecyclegraph.snapshot.EntitySnapshot
import io.superposition.lifecyclegraph.graph.GraphMutation
import io.superposition.lifecyclegraph.snapshot.SnapshotState
import io.superposition.lifecyclegraph.event.DomainEvent

/**
 * Result of applying one lifecycle transition.
 *
 * The result contains the new materialized entity snapshot and any graph mutations emitted by that
 * transition. Lifecycle policies may append shared graph mutations after the transition succeeds.
 */
final case class TransitionResult[
    Id,
    State <: SnapshotState[Id],
    Event <: DomainEvent[Id]
](
    snapshot: EntitySnapshot[Id, State, Event],
    graphMutations: Vector[GraphMutation]
):
  /**
   * Appends graph mutations while preserving the snapshot produced by the transition.
   */
  def ++(additionalGraphMutations: Vector[GraphMutation]): TransitionResult[Id, State, Event] =
    copy(graphMutations = graphMutations ++ additionalGraphMutations)
