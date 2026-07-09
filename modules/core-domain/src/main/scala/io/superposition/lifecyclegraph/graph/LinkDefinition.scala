package io.superposition.lifecyclegraph.graph

import io.superposition.lifecyclegraph.identity.EntityKindName

/**
 * Declares an allowed relationship between two entity kinds in the logical graph.
 *
 * A link definition is schema: it says which source kind may point to which target kind with a
 * stable relation type. Concrete edge changes are represented by [[GraphMutation.upsertLink]] and
 * [[GraphMutation.DeleteLink]].
 */
final case class LinkDefinition(
    relationType: RelationType,
    source: EntityKindName,
    target: EntityKindName,
    cardinality: LinkCardinality,
    required: Boolean = false,
    deletePolicy: LinkDeletePolicy = LinkDeletePolicy.Detach
):
  def accepts(from: GraphEntityRef, to: GraphEntityRef): Boolean =
    from.kind == source && to.kind == target

enum LinkCardinality:
  case OneToOne
  case OneToMany
  case ManyToOne
  case ManyToMany

enum LinkDeletePolicy:
  case Detach
  case CascadeToTarget
