package io.superposition.lifecyclegraph.lifecycle

import io.superposition.lifecyclegraph.identity.EntityEvent
import io.superposition.lifecyclegraph.identity.EntityKindName
import io.superposition.lifecyclegraph.identity.EntityRef
import io.superposition.lifecyclegraph.identity.EntityState

/**
 * Erased entity identity used for lifecycle diagnostics and cross-subject checks.
 */
final case class LifecycleSubjectRef(
    kind: EntityKindName,
    id: String
)

object LifecycleSubjectRef:
  def fromEntityRef[Id, State <: EntityState[Id], Event <: EntityEvent[Id]](
      ref: EntityRef[Id, State, Event]
  ): LifecycleSubjectRef =
    LifecycleSubjectRef(
      kind = ref.kind.name,
      id = ref.kind.idCodec.render(ref.id)
    )
