package oracleslens.db

import oracleslens.db.UnresolvedQueryCompilationException.{IncorrectSelectClauseException, NoTableClauseException}

/**
 * Sample JSON
 * {
 *  "version": 1,
 *  "from": "MatchStatsTbl",
 *  "select": ["SummonerMatchFk", "Win", "TotalGold"],
 *  "where": {
 *      "and": [
 *        {
 *          "column": "Lane",
 *          "operator": "eq",
 *          "value": "MIDDLE"
 *        },
 *        {
 *          "column": "TotalGold",
 *          "operator": "gte",
 *          "value": 10000
 *        }
 *      ]
 *    },
 *    "orderBy": [
 *      {
 *        "column": "TotalGold",
 *        "direction": "desc"
 *      }
 *    ],
 *    "limit": 20
 *  }
 */

case class UnresolvedColumnFilter(
  columnName: String,
  operator: String,
  value: String
)

case class UnresolvedSortClause(
  columnName: String,
  direction: String
)

// TODO: may still need a version parse, but this should suffice for now
class UnresolvedQuery(
  val selectClause: Vector[String],
  val table: String,
  val whereClause: Vector[UnresolvedColumnFilter] = Vector.empty[UnresolvedColumnFilter],
  val sortClause: Vector[UnresolvedSortClause] = Vector.empty[UnresolvedSortClause],
  val limit: Integer = 100
)

object UnresolvedQuery {
  def apply(json: ujson.Value): UnresolvedQuery = {
    val selectClause = json.obj.getOrElse("select", throw IncorrectSelectClauseException("Query must contain a SELECT clause"))
      .arr.map(_.str).toVector
    if (selectClause.isEmpty) throw IncorrectSelectClauseException("No columns found in SELECT clause")

    val table: String = json.obj.getOrElse("from", throw NoTableClauseException()).str

    // TODO: for now, we only support AND ops in our filter
    val whereClause = json.obj.get("where").map { filterPart =>
      filterPart("and").arr.map(filter => parseWhereClause(filter)).toVector
    }.getOrElse(Vector.empty[UnresolvedColumnFilter])

    val sortClause = json.obj.get("orderBy").map { orderBy =>
      orderBy.arr.map(sortClause => parseSortClause(sortClause)).toVector
    }.getOrElse(Vector.empty[UnresolvedSortClause])

    val limit = json.obj.get("limit")
      .map(_.num.toInt)
      .getOrElse(100)

    new UnresolvedQuery(selectClause, table, whereClause, sortClause, limit)
  }

  private def parseWhereClause(colFilter: ujson.Value): UnresolvedColumnFilter = {
    val column = colFilter.obj.get("column").getOrElse {
      throw UnresolvedQueryCompilationException.MissingWhereFieldException("column")
    }.str
    val op = colFilter.obj.get("operator").getOrElse {
      throw UnresolvedQueryCompilationException.MissingWhereFieldException("operator")
    }.str
    val value = colFilter.obj.get("value").getOrElse {
      throw UnresolvedQueryCompilationException.MissingWhereFieldException("value")
    }.str

    UnresolvedColumnFilter(column, op, value)
  }

  private def parseSortClause(orderPart: ujson.Value): UnresolvedSortClause = {
    val column = orderPart.obj.get("column").getOrElse {
      throw UnresolvedQueryCompilationException.MissingSortFieldException("column")
    }.str
    val direction = orderPart.obj.get("direction").getOrElse {
      throw UnresolvedQueryCompilationException.MissingSortFieldException("direction")
    }.str

    UnresolvedSortClause(column, direction)
  }
}
