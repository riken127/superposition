package io.superposition.lifecyclegraph.event

import io.superposition.lifecyclegraph.validation.*

/**
 * Principal, service, or integration that observed or emitted a domain event.
 */
opaque type EventActor = String

object EventActor:
  private val MaxLength = 256
  private val Field = FieldPath.unsafe("event.actor")
  private val Label = "event actor"

  def from(value: String): CommonValidationResult[EventActor] =
    StringValue.from(value, Field, MaxLength)(identity)

  def unsafe(value: String): EventActor =
    StringValue.unsafe(value, Label)(from)

  extension (actor: EventActor) def value: String = actor
