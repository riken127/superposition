package io.superposition.lifecyclegraph.validation

/**
 * Reusable invalid-value reasons shared by core domain validators.
 */
enum CommonValidationReason extends ValidationReason:
  case MalformedUuid
  case InvalidEntityKindName
  case InvalidFieldPath
  case InvalidSnapshotVersion
  case InvalidEventId
  case InvalidRelationType
  case InvalidTimestamp
  case InvalidTransitionName
