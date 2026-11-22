package oracleslens.db

sealed abstract class QueryCompilationException(
  message: String,
  cause: Throwable = null
) extends RuntimeException(message, cause)

// TODO: do i even need to separate these into unresolved and resolved? in the end, it's all just query compilation no?
sealed abstract class UnresolvedQueryCompilationException(
  message: String,
  cause: Throwable = null
) extends QueryCompilationException(message, cause)

object UnresolvedQueryCompilationException {
  final case class MissingSortField(field: String)
    extends QueryCompilationException(s"Missing field in ORDER BY clause: $field")

  final case class IncorrectSelectClause(message: String)
    extends QueryCompilationException(message)

  final case class MissingWhereField(field: String)
    extends QueryCompilationException(s"Missing field in WHERE clause: $field")

  final case class NoTableClause()
    extends QueryCompilationException("No table specified for query")

  final case class UnknownTable(tableName: String)
    extends QueryCompilationException(s"Unknown table: $tableName")
}
