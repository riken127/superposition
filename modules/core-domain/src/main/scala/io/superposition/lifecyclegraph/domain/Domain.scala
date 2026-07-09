package io.superposition.lifecyclegraph.domain

import java.time.Instant

final case class EntityId(value: String) extends AnyVal
final case class EntityType(value: String) extends AnyVal
final case class EventId(value: String) extends AnyVal
final case class CorrelationId(value: String) extends AnyVal
final case class CausationId(value: String) extends AnyVal
final case class Actor(value: String) extends AnyVal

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
