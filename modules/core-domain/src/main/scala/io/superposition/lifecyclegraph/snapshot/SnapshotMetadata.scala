package io.superposition.lifecyclegraph.snapshot

import io.superposition.lifecyclegraph.event.EventId
import io.superposition.lifecyclegraph.event.CorrelationId
import java.time.Instant

final case class SnapshotMetadata(
    createdAt: Instant,
    updatedAt: Instant,
    lastEventId: EventId,
    lastObservedAt: Instant,
    lastCorrelationId: CorrelationId
)
