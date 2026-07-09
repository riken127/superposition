# Query Access Model

Query access starts with a small `GraphQueryService` interface. It returns
logical graph nodes and relationships using domain identifiers.

Future query work should separate:

- API contracts in `query-api` and `proto-contracts`.
- Transport concerns in `grpc-server`.
- Persistence-specific reads in `graph-neo4j`.
- Runtime assembly in `app-query`.
