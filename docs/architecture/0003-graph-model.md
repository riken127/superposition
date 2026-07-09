# Graph Model

`graph-model` represents the logical graph, not a database-specific schema.

It contains:

- `GraphNode`
- `GraphRelationship`
- `GraphMutation`
- `GraphMutationBatch`

Cypher, Neo4j constraints, transactions, and driver behavior belong in
`graph-neo4j`. Query APIs should describe graph reads without embedding Cypher.
