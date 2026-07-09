package io.superposition.lifecyclegraph.graph

final case class GraphNode(
    ref: GraphEntityRef,
    properties: GraphProperties
)

final case class GraphRelationship(
    from: GraphEntityRef,
    to: GraphEntityRef,
    relationType: RelationType,
    properties: GraphProperties
)

final case class GraphMutationBatch(mutations: Vector[GraphMutation]):
  def ++(other: GraphMutationBatch): GraphMutationBatch =
    GraphMutationBatch(mutations ++ other.mutations)

  def isEmpty: Boolean =
    mutations.isEmpty

object GraphMutationBatch:
  val empty: GraphMutationBatch =
    GraphMutationBatch(Vector.empty)
