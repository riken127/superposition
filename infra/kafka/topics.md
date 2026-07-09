# Kafka Topics

Kafka integration is not wired yet. Expected topic families:

- `superposition.lifecycle-events`: inbound domain lifecycle events.
- `superposition.graph-commands`: graph-affecting command requests.
- `superposition.dead-letter`: events or commands that cannot be processed.

Topic names, partitions, retention, schemas, and retry behavior should be
decided when `event-kafka` is implemented.
