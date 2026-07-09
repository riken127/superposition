# Contributing

## Development Setup

Install Java 21 and sbt 1.12.10, then run:

```bash
sbt compile
sbt test
```

Use `scripts/check.sh` before opening a pull request.

## Code Style

- Scala code is formatted with Scalafmt.
- Scalafix is used for import organization and unused-code cleanup.
- Public APIs should use explicit return types.
- Prefer small, readable types over magic implicits or global state.

## Testing Expectations

- Pure domain and engine logic should have focused unit tests.
- Adapter modules should be tested at their boundary first.
- Examples should demonstrate a small vertical slice, not production wiring.

## Module Ownership

Each module owns its own package surface and should document meaningful changes
close to the code. Cross-module changes should explain why the dependency
direction is still valid.

## Dependency Direction

- `core-domain` depends on no internal modules.
- `graph-model` depends on `core-domain`.
- `lifecycle-engine` depends on `core-domain` and `graph-model`.
- API and adapter modules depend inward on domain, graph, and engine modules.
- Domain logic must not live in adapters.

## Commits and Pull Requests

- Keep commits scoped to one concern.
- Include tests or explain why no test is useful.
- Update docs when changing architecture or module responsibilities.
- Link ADRs for decisions that affect dependency direction or runtime design.

## Adding a Lifecycle

1. Model events and states in the owning domain or example module.
2. Define transitions with `LifecycleDefinition`.
3. Prove at least one valid and one invalid transition with tests.
4. Keep adapter-specific persistence or messaging outside the lifecycle definition.

## Adding an Adapter

1. Start from an interface in the adapter module.
2. Keep protocol or database details inside the adapter.
3. Accept domain, graph, or API types from inward modules.
4. Add integration tests only once the runtime dependency is wired.
