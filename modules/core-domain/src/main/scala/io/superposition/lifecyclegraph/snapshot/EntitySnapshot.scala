package io.superposition.lifecyclegraph.snapshot

import io.superposition.lifecyclegraph.event.DomainEvent
import io.superposition.lifecyclegraph.identity.EntityRef
import io.superposition.lifecyclegraph.identity.SnapshotVersion

final case class EntitySnapshot[
    Id,
    State <: SnapshotState[Id],
    Event <: DomainEvent[Id]
](
    subject: EntityRef[Id, State, Event],
    state: State,
    version: SnapshotVersion,
    metadata: SnapshotMetadata
)
