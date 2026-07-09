package io.superposition.lifecyclegraph.api.query

import io.superposition.lifecyclegraph.domain.EntityId
import io.superposition.lifecyclegraph.graph.GraphNode
import io.superposition.lifecyclegraph.graph.GraphRelationship

trait GraphQueryService:
  def node(id: EntityId): Either[GraphQueryError, Option[GraphNode]]

  def relationships(id: EntityId): Either[GraphQueryError, Vector[GraphRelationship]]

final case class GraphQueryError(message: String)
