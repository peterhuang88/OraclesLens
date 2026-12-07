package oracleslens.db

abstract class ResolvedClause {
  def toSqlString(): String
}

case class ResolvedSelectClause(columns: Vector[Column]) extends ResolvedClause {
  override def toSqlString() = s"SELECT ${columns.map(_.name).mkString(",")}"
}

case class TableClause(table: TableSchema) extends ResolvedClause {
  override def toSqlString() = s"FROM ${table.name}"
}

class ResolvedQuery(
  selectClause: ResolvedSelectClause,
  table: TableClause,
  columnFilters: Vector[ResolvedColumnFilter],
  sortClause: Vector[ResolvedSortClause],
  limit: Integer
)

object ResolvedQuery {
  def apply(query: UnresolvedQuery): ResolvedQuery = {
    // get table
    val table = Schema.tables
      .find(_.name == query.table)
      .getOrElse {
        throw  ResolvedQueryCompilationException.UnknownTableException(query.table)
      }

    // TOOD: select clause, then other clauses



  }
}
