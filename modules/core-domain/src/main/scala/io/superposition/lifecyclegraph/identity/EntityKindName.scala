package io.superposition.lifecyclegraph.identity

import io.superposition.lifecyclegraph.validation.*

/**
 * Stable logical name for an entity kind.
 *
 * The value is used at system boundaries such as registries, graph labels, logs, and serialized
 * metadata. It is intentionally separate from Scala class names so domain modules can evolve their
 * implementation without changing external identifiers.
 */
opaque type EntityKindName = String

object EntityKindName:
  private val MaxLength = 128
  private val Field = FieldPath.unsafe("entityKindName")

  def from(value: String): Either[DomainError[CommonValidationReason], EntityKindName] =
    val normalized = value.trim

    if normalized.isEmpty then Left(DomainError.EmptyValue(Field))
    else if normalized.length > MaxLength then Left(DomainError.ValueTooLong(Field, MaxLength))
    else Right(normalized)

  def unsafe(value: String): EntityKindName =
    from(value) match
      case Right(name) =>
        name
      case Left(error) =>
        throw IllegalArgumentException(s"Invalid entity kind name: $error")

  extension (name: EntityKindName) def value: String = name
