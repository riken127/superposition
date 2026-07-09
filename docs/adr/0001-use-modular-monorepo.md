# 0001: Use a Modular Monorepo

Status: accepted

## Context

The system needs domain logic, graph modeling, adapters, API contracts, apps,
examples, and tests to evolve together while preserving dependency direction.

## Decision

Use an sbt multi-project repository with one module per major responsibility.
Domain and graph concepts sit at the center. Kafka, Neo4j, gRPC, and app modules
depend inward and expose boundaries before concrete runtime implementations.

## Consequences

- Local development can compile and test all modules together.
- Ownership and documentation stay close to code.
- Dependency direction is visible in `build.sbt`.
- The repository will need continued discipline to avoid accidental coupling.

## Alternatives Considered

- Separate repositories per adapter: rejected because early contracts are still
  changing quickly.
- Single sbt module: rejected because it would obscure ownership and dependency
  direction.
