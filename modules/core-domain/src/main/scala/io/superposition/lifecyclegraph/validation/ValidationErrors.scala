package io.superposition.lifecyclegraph.validation

/**
 * Non-empty collection of validation errors.
 *
 * Keeping invalid results non-empty prevents callers from representing a failed validation without
 * explaining what failed.
 */
final case class ValidationErrors[+E] private (
    values: Vector[E]
):
  def ++[E2 >: E](other: ValidationErrors[E2]): ValidationErrors[E2] =
    ValidationErrors.unsafe(values ++ other.values)

object ValidationErrors:
  def one[E](error: E): ValidationErrors[E] =
    ValidationErrors(Vector(error))

  def unsafe[E](errors: Vector[E]): ValidationErrors[E] =
    if errors.isEmpty then
      throw IllegalArgumentException("ValidationErrors must contain at least one error")
    else ValidationErrors(errors)
