// Placeholder indexes for the future Neo4j adapter.
// Keep Cypher out of core graph and query modules.

CREATE INDEX entity_type_index IF NOT EXISTS
FOR (entity:Entity)
ON (entity.entityType);
