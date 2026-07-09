package io.superposition.lifecyclegraph.validation

/**
 * Validation result specialized for structured domain errors.
 *
 * The reason type lets each domain expose a closed set of invalid-value causes while still sharing
 * common error shapes such as missing values and excessive length.
 */
type DomainValidationResult[+Reason <: ValidationReason, +A] =
  ValidationResult[DomainError[Reason], A]

/**
 * Domain validation result for reusable validation reasons defined by the core domain.
 */
type CommonValidationResult[+A] =
  DomainValidationResult[CommonValidationReason, A]
