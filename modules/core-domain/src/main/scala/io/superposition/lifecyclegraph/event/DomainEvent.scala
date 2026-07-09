package io.superposition.lifecyclegraph.event

import io.superposition.lifecyclegraph.identity.EntityEvent

/**
 * Marker trait for business facts accepted by the lifecycle engine.
 *
 * Occurrence data such as subject, version, event id, timestamps, and provenance belongs in
 * [[EventEnvelope]].
 */
trait DomainEvent[Id] extends EntityEvent[Id]
