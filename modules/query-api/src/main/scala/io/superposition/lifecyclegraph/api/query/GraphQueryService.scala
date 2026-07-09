package io.superposition.lifecyclegraph.api.query

import io.superposition.lifecyclegraph.graph.GraphEntityRef
import io.superposition.lifecyclegraph.graph.GraphNode
import io.superposition.lifecyclegraph.graph.GraphRelationship

trait GraphQueryService:
  def node(ref: GraphEntityRef): Either[GraphQueryError, Option[GraphNode]]

  def relationships(ref: GraphEntityRef): Either[GraphQueryError, Vector[GraphRelationship]]

final case class GraphQueryError(message: String)
