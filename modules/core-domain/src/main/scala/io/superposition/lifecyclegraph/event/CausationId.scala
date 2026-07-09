package io.superposition.lifecyclegraph.event

import io.superposition.lifecyclegraph.validation.*

/**
 * Identifier of the event or command that directly caused another event.
 */
opaque type CausationId = String

object CausationId:
  private val MaxLength = 256
  private val Field = FieldPath.unsafe("event.causationId")
  private val Label = "causation id"

  def from(value: String): CommonValidationResult[CausationId] =
    StringValue.from(value, Field, MaxLength)(identity)

  def unsafe(value: String): CausationId =
    StringValue.unsafe(value, Label)(from)

  extension (causationId: CausationId) def value: String = causationId
