package io.superposition.lifecyclegraph.identity

/**
 * Marker trait for the materialized state of an entity.
 *
 * The identifier type ties snapshots back to the entity identity accepted by the lifecycle.
 */
trait EntityState[Id]

/**
 * Marker trait for events that may evolve an entity.
 *
 * The identifier type keeps events aligned with the entity lifecycle they target.
 */
trait EntityEvent[Id]
