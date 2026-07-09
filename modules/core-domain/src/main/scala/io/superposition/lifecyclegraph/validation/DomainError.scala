package io.superposition.lifecyclegraph.validation

/**
 * Represents a structured validation error.
 *
 * This type carries data instead of pre-rendered human messages so callers can render errors for
 * logs, APIs, or user interfaces without losing structure.
 */
enum DomainError[+Reason <: ValidationReason]:
  case EmptyValue(field: FieldPath)
  case InvalidValue(field: FieldPath, reason: Reason)
  case ValueTooLong(field: FieldPath, maxLength: Int)
