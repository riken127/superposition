package io.superposition.lifecyclegraph.event

import io.superposition.lifecyclegraph.validation.*

/**
 * Stable identifier for a received domain event.
 *
 * Event ids are used for idempotency, audit trails, and causality links. They intentionally do not
 * prescribe a UUID format so boundary adapters can preserve ids from upstream systems.
 */
opaque type EventId = String

object EventId:
  private val MaxLength = 256
  private val Field = FieldPath.unsafe("event.id")
  private val Label = "event id"

  def from(value: String): CommonValidationResult[EventId] =
    StringValue.from(value, Field, MaxLength)(identity)

  def unsafe(value: String): EventId =
    StringValue.unsafe(value, Label)(from)

  extension (eventId: EventId) def value: String = eventId
