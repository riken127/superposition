package io.superposition.lifecyclegraph.validation

/**
 * Shared validation for domain values represented by trimmed, bounded strings.
 */
object StringValue:
  def from[A](
      value: String,
      field: FieldPath,
      maxLength: Int
  )(construct: String => A): CommonValidationResult[A] =
    val normalized = value.trim

    if normalized.isEmpty then ValidationResult.invalid(DomainError.EmptyValue(field))
    else if normalized.length > maxLength then
      ValidationResult.invalid(DomainError.ValueTooLong(field, maxLength))
    else ValidationResult.valid(construct(normalized))

  def unsafe[A](
      value: String,
      label: String
  )(parse: String => CommonValidationResult[A]): A =
    parse(value) match
      case ValidationResult.Valid(parsed) =>
        parsed
      case ValidationResult.Invalid(errors) =>
        throw IllegalArgumentException(s"Invalid $label: $errors")
