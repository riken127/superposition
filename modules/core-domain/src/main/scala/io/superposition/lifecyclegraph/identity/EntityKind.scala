package io.superposition.lifecyclegraph.identity

/**
 * Describes a type-safe entity model supported by the lifecycle engine.
 *
 * An [[EntityKind]] binds together an entity identifier type, its materialized state type, and the
 * event type that can evolve that state.
 *
 * The `name` is a stable logical name used at system boundaries, such as serialization, registries,
 * Kafka metadata, logs, or graph labels. Inside the core domain, the type parameters provide the
 * actual safety.
 *
 * @tparam Id
 *   the strongly typed identifier of the entity
 * @tparam State
 *   the materialized state/snapshot representation of the entity
 * @tparam Event
 *   the event type accepted by this entity lifecycle
 */
trait EntityKind[
    Id: EntityIdCodec,
    State <: EntityState[Id],
    Event <: EntityEvent[Id]
]:
  def name: EntityKindName

  final def idCodec: EntityIdCodec[Id] =
    summon[EntityIdCodec[Id]]
