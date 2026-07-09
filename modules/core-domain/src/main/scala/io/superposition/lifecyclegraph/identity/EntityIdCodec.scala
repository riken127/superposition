package io.superposition.lifecyclegraph.identity

import io.superposition.lifecyclegraph.validation.*

/**
 * Encodes and decodes an entity identifier at system boundaries.
 *
 * Implementations keep the in-memory identifier type precise while providing a stable string form
 * for persistence, transport, logging, and graph metadata.
 *
 * @tparam Id
 *   the strongly typed identifier handled by this codec
 */
trait EntityIdCodec[Id]:
  type Reason <: ValidationReason

  def render(id: Id): String

  def parse(value: String): DomainValidationResult[Reason, Id]
