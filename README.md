# superposition

`superposition` is a lifecycle graph materialization engine. It consumes domain
events and commands, applies lifecycle transitions, and materializes entity
snapshots and relationships into a logical graph model.

This repository is intentionally a modular Scala platform foundation. Kafka,
Neo4j, gRPC, and Protobuf integration points are represented as modules and
interfaces, but production adapters are not implemented yet.

## Architecture

The first version keeps domain logic inward and pure:

- `core-domain`: stable domain identifiers, lifecycle events, snapshots, and processed events.
- `graph-model`: logical graph nodes, relationships, and mutation batches.
- `lifecycle-engine`: pure transition evaluation and snapshot/materialization output.
- `command-api`: command ADTs for graph-affecting requests.
- `query-api`: graph query service interface.
- `graph-neo4j`: future Neo4j repository adapter boundary.
- `event-kafka`: future Kafka consumer adapter boundary.
- `proto-contracts`: future Protobuf contracts.
- `grpc-server`: future gRPC server boundary.
- `app-ingestor`: future ingestion runtime.
- `app-query`: future query runtime.
- `testkit`: shared fixture builders for tests.
- `examples/payment-risk`: tiny vertical slice demonstrating lifecycle transitions.

## Local Development

Requirements:

- Java 21
- sbt 1.12.10
- GNU Make for `make` shortcuts

Common commands:

```bash
make compile
make test
make fmt
make check
make bloop
```

The Makefile keeps sbt boot, Ivy, and Coursier state inside the repository
workspace so local shells and IDE imports use the same generated state. The
underlying sbt commands are still available directly:

```bash
sbt compile
sbt test
sbt scalafmtAll scalafmtSbt
sbt scalafmtCheckAll scalafmtSbtCheck
sbt scalafixAll
sbt check
```

Script wrappers are available under `scripts/`:

```bash
scripts/compile.sh
scripts/test.sh
scripts/format.sh
scripts/lint.sh
scripts/check.sh
scripts/run-local.sh
```

## Current Status

Implemented:

- Multi-project sbt build.
- Pure lifecycle engine skeleton.
- Logical graph mutation model.
- Payment risk example with an MUnit test.
- Backstage catalog metadata.
- ADR and architecture docs.
- Local and CI workflow placeholders.

Intentionally not implemented yet:

- Kafka consumers/producers.
- Neo4j driver integration and Cypher generation.
- gRPC service implementation.
- Protobuf code generation.
- Runtime configuration, deployment, and observability.

## Next Milestones

1. Expand lifecycle definitions with validation and versioning.
2. Define graph relationship materialization rules.
3. Add Protobuf schemas and code generation.
4. Implement Neo4j repository adapter behind `GraphRepository`.
5. Implement Kafka ingestion behind `EventConsumer`.
6. Wire local docker-compose services into app modules.
