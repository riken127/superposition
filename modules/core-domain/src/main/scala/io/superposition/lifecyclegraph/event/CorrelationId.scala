package io.superposition.lifecyclegraph.event

import io.superposition.lifecyclegraph.validation.*

/**
 * Identifier that groups events produced by the same logical workflow or request.
 */
opaque type CorrelationId = String

object CorrelationId:
  private val MaxLength = 256
  private val Field = FieldPath.unsafe("event.correlationId")
  private val Label = "correlation id"

  def from(value: String): CommonValidationResult[CorrelationId] =
    StringValue.from(value, Field, MaxLength)(identity)

  def unsafe(value: String): CorrelationId =
    StringValue.unsafe(value, Label)(from)

  extension (correlationId: CorrelationId) def value: String = correlationId
