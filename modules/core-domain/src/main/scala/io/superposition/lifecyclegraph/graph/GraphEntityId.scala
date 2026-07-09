package io.superposition.lifecyclegraph.graph

import io.superposition.lifecyclegraph.validation.*

/**
 * Stable string identifier for an entity inside the logical graph model.
 */
opaque type GraphEntityId = String

object GraphEntityId:
  private val MaxLength = 256
  private val Field = FieldPath.unsafe("graph.entityId")
  private val Label = "graph entity id"

  def from(value: String): CommonValidationResult[GraphEntityId] =
    StringValue.from(value, Field, MaxLength)(identity)

  def unsafe(value: String): GraphEntityId =
    StringValue.unsafe(value, Label)(from)

  extension (id: GraphEntityId) def value: String = id
