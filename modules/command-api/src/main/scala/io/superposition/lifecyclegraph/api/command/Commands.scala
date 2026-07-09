package io.superposition.lifecyclegraph.api.command

import io.superposition.lifecyclegraph.graph.GraphEntityRef
import io.superposition.lifecyclegraph.graph.GraphProperties
import io.superposition.lifecyclegraph.graph.RelationType

sealed trait GraphCommand

final case class RequestLink(
    from: GraphEntityRef,
    to: GraphEntityRef,
    relationType: RelationType,
    properties: GraphProperties
) extends GraphCommand

final case class RequestUnlink(
    from: GraphEntityRef,
    to: GraphEntityRef,
    relationType: RelationType
) extends GraphCommand

final case class EnrichEntity(
    ref: GraphEntityRef,
    properties: GraphProperties
) extends GraphCommand
