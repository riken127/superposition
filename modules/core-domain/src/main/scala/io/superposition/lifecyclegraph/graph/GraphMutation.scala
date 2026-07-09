package io.superposition.lifecyclegraph.graph

/**
 * Mutation that can be applied to the logical lifecycle graph.
 *
 * These mutations are storage-neutral. Database-specific concepts such as Cypher, Neo4j labels,
 * transactions, or indexes belong in graph adapters.
 */
sealed trait GraphMutation

object GraphMutation:
  final case class UpsertNode(
      ref: GraphEntityRef,
      properties: GraphProperties = GraphProperties.empty
  ) extends GraphMutation

  final case class DeleteNode(ref: GraphEntityRef) extends GraphMutation

  final case class UpsertLink private[graph] (
      from: GraphEntityRef,
      to: GraphEntityRef,
      definition: LinkDefinition,
      properties: GraphProperties = GraphProperties.empty
  ) extends GraphMutation

  def upsertLink(
      from: GraphEntityRef,
      to: GraphEntityRef,
      definition: LinkDefinition,
      properties: GraphProperties = GraphProperties.empty
  ): Either[GraphMutationError, UpsertLink] =
    if definition.accepts(from, to) then Right(UpsertLink(from, to, definition, properties))
    else Left(GraphMutationError.LinkDefinitionMismatch(definition, from, to))

  def unsafeUpsertLink(
      from: GraphEntityRef,
      to: GraphEntityRef,
      definition: LinkDefinition,
      properties: GraphProperties = GraphProperties.empty
  ): UpsertLink =
    upsertLink(from, to, definition, properties).fold(
      error => throw IllegalArgumentException(error.toString),
      identity
    )

  final case class DeleteLink(
      from: GraphEntityRef,
      to: GraphEntityRef,
      relationType: RelationType
  ) extends GraphMutation

enum GraphMutationError:
  case LinkDefinitionMismatch(
      definition: LinkDefinition,
      from: GraphEntityRef,
      to: GraphEntityRef
  )
