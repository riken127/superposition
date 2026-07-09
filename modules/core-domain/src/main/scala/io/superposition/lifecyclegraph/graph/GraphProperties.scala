package io.superposition.lifecyclegraph.graph

/**
 * Storage-neutral properties attached to projected graph nodes or links.
 */
final case class GraphProperties(values: Map[String, GraphValue]):
  def isEmpty: Boolean =
    values.isEmpty

  def ++(other: GraphProperties): GraphProperties =
    GraphProperties(values ++ other.values)

object GraphProperties:
  val empty: GraphProperties =
    GraphProperties(Map.empty)

enum GraphValue:
  case Text(value: String)
  case Bool(value: Boolean)
  case LongNumber(value: Long)
  case DecimalText(value: String)
