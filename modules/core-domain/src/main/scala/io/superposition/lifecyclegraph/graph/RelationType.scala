package io.superposition.lifecyclegraph.graph

import io.superposition.lifecyclegraph.validation.*

opaque type RelationType = String

object RelationType:
  private val MaxLength = 128
  private val Field = FieldPath.unsafe("graph.relationType")
  private val Label = "relation type"
  private val Pattern = "^[A-Z][A-Z0-9]*(?:_[A-Z0-9]+)*$".r

  def from(value: String): CommonValidationResult[RelationType] =
    StringValue.from(value, Field, MaxLength)(identity).flatMap { relationType =>
      if Pattern.matches(relationType) then ValidationResult.valid(relationType)
      else
        ValidationResult.invalid(
          DomainError.InvalidValue(Field, CommonValidationReason.InvalidRelationType)
        )
    }

  def unsafe(value: String): RelationType =
    StringValue.unsafe(value, Label)(from)

  extension (relationType: RelationType) def value: String = relationType
