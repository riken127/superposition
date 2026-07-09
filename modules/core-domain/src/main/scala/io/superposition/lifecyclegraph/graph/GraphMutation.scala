package io.superposition.lifecyclegraph.graph

/**
 * Mutation that can be applied to the lifecycle graph.
 */
sealed trait GraphMutation

final case class UpsertEntity() extends GraphMutation
