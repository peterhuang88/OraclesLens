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
  final case class MissingSortFieldException(field: String)
    extends QueryCompilationException(s"Missing field in ORDER BY clause: $field")

  final case class IncorrectSelectClauseException(message: String)
    extends QueryCompilationException(message)

  final case class MissingWhereFieldException(field: String)
    extends QueryCompilationException(s"Missing field in WHERE clause: $field")

  final case class NoTableClauseException()
    extends QueryCompilationException("No table specified for query")
}

sealed abstract class ResolvedQueryCompilationException(
  message: String,
  cause: Throwable = null
) extends QueryCompilationException(message, cause)

object ResolvedQueryCompilationException {
//  final case class InvalidSort
  final case class UnknownTableException(tableName: String)
    extends QueryCompilationException(s"Unknown table: $tableName")
}

