# Event Processing Model

Lifecycle events carry identity, entity type, event type, payload, and
provenance. The engine is pure: it receives the current snapshot explicitly and
returns either a lifecycle error or a lifecycle result.

The model avoids Kafka-specific concepts in the domain. Kafka offsets, topics,
consumer groups, retries, and dead-letter handling belong in `event-kafka` or
application modules once runtime wiring is added.
