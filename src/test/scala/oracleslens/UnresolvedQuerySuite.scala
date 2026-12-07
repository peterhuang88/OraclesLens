package oracleslens

import munit.FunSuite
import oracleslens.db.{UnresolvedColumnFilter, UnresolvedQuery, UnresolvedSortClause}
import oracleslens.db.UnresolvedQueryCompilationException.{
  IncorrectSelectClauseException, MissingSortFieldException, MissingWhereFieldException, NoTableClauseException
}

class UnresolvedQuerySuite extends FunSuite {
  private def minimal: ujson.Obj =
    ujson.Obj(
      "select" -> ujson.Arr("ChampionName"),
      "from" -> "ChampionTbl",
      "limit" -> 100
    )

  test("parses a complete query, preserving filter and sort order") {
    val query = UnresolvedQuery(ujson.read("""{
      "select": ["SummonerMatchFk", "Win", "TotalGold"],
      "from": "MatchStatsTbl",
      "where": {"and": [
        {"column": "Lane", "operator": "eq", "value": "MIDDLE"},
        {"column": "TotalGold", "operator": "gte", "value": "10000"}
      ]},
      "orderBy": [
        {"column": "TotalGold", "direction": "desc"},
        {"column": "Win", "direction": "asc"}
      ],
      "limit": 20
    }"""))

    assertEquals(query.selectClause, Vector("SummonerMatchFk", "Win", "TotalGold"))
    assertEquals(query.table, "MatchStatsTbl")
    assertEquals(query.whereClause, Vector(
      UnresolvedColumnFilter("Lane", "eq", "MIDDLE"),
      UnresolvedColumnFilter("TotalGold", "gte", "10000")
    ))
    assertEquals(query.sortClause, Vector(
      UnresolvedSortClause("TotalGold", "desc"),
      UnresolvedSortClause("Win", "asc")
    ))
    assertEquals(query.limit.intValue, 20)
  }

  test("omitted where and orderBy clauses become empty vectors") {
    val query = UnresolvedQuery(minimal)
    assertEquals(query.selectClause, Vector("ChampionName"))
    assertEquals(query.table, "ChampionTbl")
    assertEquals(query.whereClause, Vector.empty[UnresolvedColumnFilter])
    assertEquals(query.sortClause, Vector.empty[UnresolvedSortClause])
    assertEquals(query.limit.intValue, 100)
  }

  test("omitted limit defaults to 100") {
    val json = minimal
    json.obj.remove("limit")
    val query = UnresolvedQuery(json)
    assertEquals(query.limit.intValue, 100)
  }

  test("explicitly empty filter and sort arrays are accepted") {
    val json = minimal
    json("where") = ujson.Obj("and" -> ujson.Arr())
    json("orderBy") = ujson.Arr()
    val query = UnresolvedQuery(json)
    assertEquals(query.whereClause, Vector.empty[UnresolvedColumnFilter])
    assertEquals(query.sortClause, Vector.empty[UnresolvedSortClause])
  }

  test("missing select throws IncorrectSelectClause") {
    val json = minimal
    json.obj.remove("select")
    val error = intercept[IncorrectSelectClauseException](UnresolvedQuery(json))
    assertEquals(error.getMessage, "Query must contain a SELECT clause")
  }

  test("empty select throws IncorrectSelectClause") {
    val json = minimal
    json("select") = ujson.Arr()
    val error = intercept[IncorrectSelectClauseException](UnresolvedQuery(json))
    assertEquals(error.getMessage, "No columns found in SELECT clause")
  }

  test("missing from throws NoTableClause") {
    val json = minimal
    json.obj.remove("from")
    intercept[NoTableClauseException](UnresolvedQuery(json))
  }

  test("each required filter field is checked, including later filters") {
    for (field <- Vector("column", "operator", "value")) {
      val json = minimal
      val valid = ujson.Obj("column" -> "ChampionName", "operator" -> "eq", "value" -> "Ahri")
      val incomplete = ujson.Obj("column" -> "ChampionId", "operator" -> "eq", "value" -> "42")
      incomplete.obj.remove(field)
      json("where") = ujson.Obj("and" -> ujson.Arr(valid, incomplete))
      val error = intercept[MissingWhereFieldException](UnresolvedQuery(json))
      assertEquals(error.field, field)
      assertEquals(error.getMessage, s"Missing field in WHERE clause: $field")
    }
  }

  test("each required sort field is checked, including later sorts") {
    for (field <- Vector("column", "direction")) {
      val json = minimal
      val valid = ujson.Obj("column" -> "ChampionName", "direction" -> "asc")
      val incomplete = ujson.Obj("column" -> "ChampionId", "direction" -> "desc")
      incomplete.obj.remove(field)
      json("orderBy") = ujson.Arr(valid, incomplete)
      val error = intercept[MissingSortFieldException](UnresolvedQuery(json))
      assertEquals(error.field, field)
      assertEquals(error.getMessage, s"Missing field in ORDER BY clause: $field")
    }
  }
}
