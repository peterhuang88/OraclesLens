package oracleslens.db

sealed trait SortDirection
object SortDirection {
  final case class Descending() extends SortDirection
  final case class Ascending() extends SortDirection

  def parse(raw: String): SortDirection =
    raw.toLowerCase() match {
      case "desc" => Descending()
      case "asc" => Ascending()
    }
}

case class ResolvedSortClause(
  column: Column,
  direction: SortDirection
) extends ResolvedClause {
  override def toSqlString(): String = "buh"
}
