package io.superposition.lifecyclegraph.validation

/**
 * Result of validating a value.
 *
 * Invalid results carry a non-empty collection of errors so independent checks can report all
 * failures instead of stopping at the first one.
 */
enum ValidationResult[+E, +A]:
  case Valid(value: A)
  case Invalid(errors: ValidationErrors[E])

  def map[B](f: A => B): ValidationResult[E, B] =
    this match
      case Valid(value) =>
        Valid(f(value))
      case Invalid(errors) =>
        Invalid(errors)

  def flatMap[E2 >: E, B](
      f: A => ValidationResult[E2, B]
  ): ValidationResult[E2, B] =
    this match
      case Valid(value) =>
        f(value)

      case Invalid(errors) =>
        Invalid(errors)

object ValidationResult:
  def valid[A](value: A): ValidationResult[Nothing, A] =
    ValidationResult.Valid(value)

  def invalid[E](error: E): ValidationResult[E, Nothing] =
    ValidationResult.Invalid(ValidationErrors.one(error))

  def invalids[E](errors: ValidationErrors[E]): ValidationResult[E, Nothing] =
    ValidationResult.Invalid(errors)
