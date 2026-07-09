// Placeholder constraints for the future Neo4j adapter.
// Keep Cypher out of core graph and query modules.

CREATE CONSTRAINT entity_id_unique IF NOT EXISTS
FOR (entity:Entity)
REQUIRE entity.id IS UNIQUE;
