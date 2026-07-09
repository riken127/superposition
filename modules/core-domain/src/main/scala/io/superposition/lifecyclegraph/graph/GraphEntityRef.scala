package io.superposition.lifecyclegraph.graph

import io.superposition.lifecyclegraph.identity.EntityEvent
import io.superposition.lifecyclegraph.identity.EntityRef
import io.superposition.lifecyclegraph.identity.EntityState
import io.superposition.lifecyclegraph.identity.EntityKindName

/**
 * Entity identity in the erased graph model.
 *
 * Typed entity references are converted to this form at the graph projection boundary so graph
 * mutations can connect heterogeneous entity kinds.
 */
final case class GraphEntityRef(
    kind: EntityKindName,
    id: GraphEntityId
)

object GraphEntityRef:
  def fromEntityRef[Id, State <: EntityState[Id], Event <: EntityEvent[Id]](
      ref: EntityRef[Id, State, Event]
  ): GraphEntityRef =
    GraphEntityRef(
      kind = ref.kind.name,
      id = GraphEntityId.unsafe(ref.kind.idCodec.render(ref.id))
    )
