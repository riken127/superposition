package io.superposition.lifecyclegraph.identity

import io.superposition.lifecyclegraph.validation.*

/**
 * Generic validated entity identifier.
 *
 * Domain modules may define narrower identifier types, but this value object is useful wherever the
 * lifecycle engine only needs a stable, non-empty identifier string.
 */
final case class EntityId private (value: String) extends AnyVal

object EntityId:
  private val MaxLength = 256
  private val Field = FieldPath.unsafe("entityId")

  def from(value: String): Either[DomainError[CommonValidationReason], EntityId] =
    val normalized = value.trim

    if normalized.isEmpty then Left(DomainError.EmptyValue(Field))
    else if normalized.length > MaxLength then Left(DomainError.ValueTooLong(Field, MaxLength))
    else Right(EntityId(normalized))
