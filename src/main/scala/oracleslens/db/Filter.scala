package oracleslens.db

sealed trait FilterOperator
object FilterOperator {
  final case class Equal() extends FilterOperator
  final case class GreaterThan() extends FilterOperator
  final case class GreaterThanOrEqual() extends FilterOperator
  final case class LessThan() extends FilterOperator
  final case class LessThanOrEqual() extends FilterOperator

  def parse(raw: String): FilterOperator =
    raw.toLowerCase() match {
      case "eq" => Equal()
      case "gt" => GreaterThan()
      case "gte" => GreaterThanOrEqual()
      case "lt" => LessThan()
      case "lte" => LessThanOrEqual()
      case _ => throw new IllegalArgumentException("Invalid sort direction.")
    }
}

sealed trait FilterValue
object FilterValue {
  final case class Integer(value: Int) extends FilterValue
  final case class Text(value: String) extends FilterValue

  def parse(raw: Any): FilterValue =
    raw match {
      case n: Int => FilterValue.Integer(n)
      case s: String => FilterValue.Text(s)
      case _ => throw new IllegalArgumentException("Filter value must be an integer or string.")
    }
}

case class ResolvedColumnFilter(
  column: Column,
  operator: FilterOperator,
  value: FilterValue
) extends ResolvedClause {
  override def toSqlString(): String = "buh"
}
