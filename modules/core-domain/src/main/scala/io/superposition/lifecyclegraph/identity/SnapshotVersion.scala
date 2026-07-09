package io.superposition.lifecyclegraph.identity

import io.superposition.lifecyclegraph.validation.CommonValidationReason
import io.superposition.lifecyclegraph.validation.ValidationResult
import io.superposition.lifecyclegraph.validation.CommonValidationResult
import io.superposition.lifecyclegraph.validation.DomainError
import io.superposition.lifecyclegraph.validation.FieldPath

/**
 */
opaque type SnapshotVersion = Long

object SnapshotVersion:
  val First: SnapshotVersion = 1L

  def from(value: Long): CommonValidationResult[SnapshotVersion] =
    if value < 1 then
      ValidationResult.invalid(
        DomainError.InvalidValue(
          FieldPath.unsafe("snapshot.version"),
          CommonValidationReason.InvalidSnapshotVersion
        )
      )
    else ValidationResult.valid(value)

  def unsafe(value: Long): SnapshotVersion =
    from(value) match
      case ValidationResult.Valid(version) => version
      case ValidationResult.Invalid(_)     =>
        throw IllegalArgumentException(
          s"SnapshotVersion must be greater than or equal to 1, got $value"
        )

  extension (version: SnapshotVersion)
    def value: Long =
      version

    def next: SnapshotVersion =
      if version == Long.MaxValue then throw ArithmeticException("SnapshotVersion overflow")
      else version + 1

    def previous: Option[SnapshotVersion] =
      if version == First then None
      else Some(version - 1)

    def isFirst: Boolean =
      version == First
