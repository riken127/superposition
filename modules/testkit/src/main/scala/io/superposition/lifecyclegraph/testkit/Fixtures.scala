package io.superposition.lifecyclegraph.testkit

import io.superposition.lifecyclegraph.domain.Actor
import io.superposition.lifecyclegraph.domain.CorrelationId
import io.superposition.lifecyclegraph.domain.EntityId
import io.superposition.lifecyclegraph.domain.EntityType
import io.superposition.lifecyclegraph.domain.EventId
import io.superposition.lifecyclegraph.domain.LifecycleEvent
import io.superposition.lifecyclegraph.domain.Provenance

import java.time.Instant

object Fixtures {
  val entityType: EntityType =
    EntityType("fixture")

  def lifecycleEvent(eventType: String): LifecycleEvent =
    LifecycleEvent(
      id = EventId(s"event-$eventType"),
      entityId = EntityId("entity-1"),
      entityType = entityType,
      eventType = eventType,
      payload = Map("source" -> "testkit"),
      provenance = Provenance(
        correlationId = CorrelationId("correlation-1"),
        causationId = None,
        actor = Actor("testkit"),
        observedAt = Instant.parse("2026-01-01T00:00:00Z")
      )
    )
}
