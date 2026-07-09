package io.superposition.lifecyclegraph.engine

import java.time.Instant

/**
 * Compatibility event model used by the stringly demo lifecycle engine.
 *
 * The core domain now exposes the typed lifecycle model. These DTOs keep the older runtime/example
 * modules working until they are migrated to typed events and snapshots.
 */
final case class EntityId(value: String)
final case class EntityType(value: String)
final case class EventId(value: String)
final case class CorrelationId(value: String)
final case class CausationId(value: String)
final case class Actor(value: String)

final case class Provenance(
    correlationId: CorrelationId,
    causationId: Option[CausationId],
    actor: Actor,
    observedAt: Instant
)

final case class LifecycleEvent(
    id: EventId,
    entityId: EntityId,
    entityType: EntityType,
    eventType: String,
    payload: Map[String, String],
    provenance: Provenance
)

final case class Snapshot(
    entityId: EntityId,
    entityType: EntityType,
    lifecycleState: String,
    attributes: Map[String, String],
    version: Long,
    updatedAt: Instant
)

final case class ProcessedEvent(
    event: LifecycleEvent,
    snapshot: Snapshot
)
