package io.superposition.lifecyclegraph.lifecycle

import io.superposition.lifecyclegraph.event.EventId
import io.superposition.lifecyclegraph.identity.EntityKindName
import io.superposition.lifecyclegraph.identity.SnapshotVersion

/**
 * Closed set of lifecycle execution failures.
 */
enum LifecycleError:
  /**
   * The event targets a different entity kind than the lifecycle handles.
   */
  case EntityKindMismatch(expected: EntityKindName, actual: EntityKindName)

  /**
   * The supplied current snapshot belongs to a different entity instance than the event.
   */
  case EntitySubjectMismatch(expected: LifecycleSubjectRef, actual: LifecycleSubjectRef)

  /**
   * No transition accepted the incoming event for the current snapshot version.
   */
  case InvalidTransition(eventId: EventId, currentVersion: Option[SnapshotVersion])

  /**
   * The incoming event version does not follow the current snapshot version.
   */
  case StaleEventVersion(expected: SnapshotVersion, actual: SnapshotVersion)

  /**
   * A lifecycle policy rejected the event for a domain-specific reason.
   */
  case PolicyRejected(reason: String)
