package io.superposition.lifecyclegraph.api.command

import io.superposition.lifecyclegraph.domain.EntityId

sealed trait GraphCommand

final case class RequestLink(
    from: EntityId,
    to: EntityId,
    relationshipType: String,
    attributes: Map[String, String]
) extends GraphCommand

final case class RequestUnlink(
    from: EntityId,
    to: EntityId,
    relationshipType: String
) extends GraphCommand

final case class EnrichEntity(
    entityId: EntityId,
    attributes: Map[String, String]
) extends GraphCommand
