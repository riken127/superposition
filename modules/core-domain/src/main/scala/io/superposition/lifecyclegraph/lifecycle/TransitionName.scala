package io.superposition.lifecyclegraph.lifecycle

import io.superposition.lifecyclegraph.validation.*

/**
 * Stable logical name for a lifecycle transition.
 *
 * Transition names are intended for diagnostics, audit trails, metrics, and transition registries.
 * They are separate from Scala class names so lifecycle definitions can evolve internally without
 * changing their public vocabulary.
 */
opaque type TransitionName = String

object TransitionName:
  private val MaxLength = 128
  private val Field = FieldPath.unsafe("lifecycle.transition.name")
  private val Label = "transition name"
  private val Pattern = "^[a-z][a-z0-9]*(?:-[a-z0-9]+)*$".r

  def from(value: String): CommonValidationResult[TransitionName] =
    StringValue.from(value, Field, MaxLength)(identity).flatMap { name =>
      if Pattern.matches(name) then ValidationResult.valid(name)
      else
        ValidationResult.invalid(
          DomainError.InvalidValue(Field, CommonValidationReason.InvalidTransitionName)
        )
    }

  def unsafe(value: String): TransitionName =
    StringValue.unsafe(value, Label)(from)

  extension (name: TransitionName) def value: String = name
