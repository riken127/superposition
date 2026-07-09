package io.superposition.lifecyclegraph.graph

import io.superposition.lifecyclegraph.domain.EntityId
import io.superposition.lifecyclegraph.domain.EntityType

final case class GraphNode(
    id: EntityId,
    entityType: EntityType,
    labels: Set[String],
    properties: Map[String, String]
)

final case class GraphRelationship(
    from: EntityId,
    to: EntityId,
    relationshipType: String,
    properties: Map[String, String]
)

enum GraphMutation:
  case UpsertNode(node: GraphNode)
  case DeleteNode(id: EntityId)
  case UpsertRelationship(relationship: GraphRelationship)
  case DeleteRelationship(from: EntityId, to: EntityId, relationshipType: String)

final case class GraphMutationBatch(mutations: Vector[GraphMutation]):
  def ++(other: GraphMutationBatch): GraphMutationBatch =
    GraphMutationBatch(mutations ++ other.mutations)

  def isEmpty: Boolean =
    mutations.isEmpty

object GraphMutationBatch:
  val empty: GraphMutationBatch =
    GraphMutationBatch(Vector.empty)
