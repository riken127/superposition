package io.superposition.lifecyclegraph.examples.paymentrisk

import io.superposition.lifecyclegraph.domain.EntityId
import io.superposition.lifecyclegraph.domain.EventId
import io.superposition.lifecyclegraph.engine.DefaultLifecycleEngine

import java.time.Instant

class PaymentLifecycleSuite extends munit.FunSuite {
  test("a valid payment transition creates a snapshot and graph mutation batch") {
    val engine = DefaultLifecycleEngine()
    val event = PaymentLifecycle.lifecycleEvent(
      paymentId = EntityId("payment-1"),
      eventId = EventId("event-1"),
      event = PaymentCreated(amount = "42.00", currency = "EUR"),
      observedAt = Instant.parse("2026-01-01T00:00:00Z")
    )

    val result = engine(PaymentLifecycle.definition, event, current = None)

    assertEquals(result.map(_.snapshot.lifecycleState), Right("Created"))
    assert(result.exists(_.graphMutations.mutations.nonEmpty))
  }
}
