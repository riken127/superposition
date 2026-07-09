package io.superposition.lifecyclegraph.adapters.neo4j

import io.superposition.lifecyclegraph.graph.GraphMutationBatch

trait GraphRepository:
  def commit(batch: GraphMutationBatch): Either[GraphRepositoryError, Unit]

final case class GraphRepositoryError(message: String)
