package io.superposition.lifecyclegraph.event

import io.superposition.lifecyclegraph.identity.EntityRef
import io.superposition.lifecyclegraph.identity.EntityState
import io.superposition.lifecyclegraph.identity.SnapshotVersion

/**
 * Recorded occurrence of a typed domain event for a specific entity lifecycle.
 */
final case class EventEnvelope[Id, State <: EntityState[Id], Event <: DomainEvent[Id]](
    subject: EntityRef[Id, State, Event],
    payload: Event,
    version: SnapshotVersion,
    metadata: EventMetadata
)
