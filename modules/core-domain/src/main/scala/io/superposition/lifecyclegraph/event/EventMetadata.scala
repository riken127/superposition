package io.superposition.lifecyclegraph.event

import java.time.Instant

/**
 * Provenance and routing metadata attached to an event envelope.
 *
 * The payload itself stays in [[EventEnvelope.payload]]. Metadata is reserved for cross-cutting
 * concerns such as idempotency, tracing, causality, auditing, and event-time ordering.
 */
final case class EventMetadata(
    eventId: EventId,
    correlationId: CorrelationId,
    causationId: Option[CausationId],
    actor: Option[EventActor],
    observedAt: Instant
)
