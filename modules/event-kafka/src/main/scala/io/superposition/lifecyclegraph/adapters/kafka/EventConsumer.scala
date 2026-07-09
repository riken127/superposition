package io.superposition.lifecyclegraph.adapters.kafka

import io.superposition.lifecyclegraph.domain.LifecycleEvent

trait EventConsumer:
  def subscribe(
      handler: LifecycleEvent => Either[EventConsumerError, Unit]
  ): Either[EventConsumerError, Unit]

final case class EventConsumerError(message: String)
