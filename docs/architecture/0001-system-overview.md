# System Overview

`superposition` materializes lifecycle events into snapshots and graph mutations.
The core path is:

1. A lifecycle event is accepted by an ingestion boundary.
2. The lifecycle engine validates the event against a lifecycle definition.
3. The engine produces a new snapshot and logical graph mutation batch.
4. A graph repository adapter persists the logical mutations.
5. Query APIs expose graph views through adapter-backed services.

The current code implements steps 2 and 3 only. Runtime ingestion, persistence,
and serving are intentionally placeholders.
