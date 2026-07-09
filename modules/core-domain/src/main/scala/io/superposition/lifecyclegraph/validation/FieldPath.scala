package io.superposition.lifecyclegraph.validation

/**
 * Represents a validated field path inside a domain object.
 *
 * This avoids passing raw strings everywhere while still allowing the field name to be rendered at
 * system boundaries.
 */
opaque type FieldPath = String

object FieldPath:
  def from(value: String): Either[DomainError[CommonValidationReason], FieldPath] =
    val normalized = value.trim

    if normalized.isEmpty() then Left(DomainError.EmptyValue(FieldPath.unsafe("fieldPath")))
    else Right(normalized)

  def unsafe(value: String): FieldPath =
    val normalized = value.trim

    if normalized.isEmpty() then throw IllegalArgumentException("FieldPath must not be empty")

    normalized

  extension (fieldPath: FieldPath) def value: String = fieldPath
