package io.superposition.lifecyclegraph.identity

/**
 * Reference to a typed entity without carrying its materialized state.
 *
 * The kind provides the lifecycle contract and the identifier points at a specific entity instance.
 */
final case class EntityRef[
    Id,
    State <: EntityState[Id],
    Event <: EntityEvent[Id]
](
    kind: EntityKind[Id, State, Event],
    id: Id
)
