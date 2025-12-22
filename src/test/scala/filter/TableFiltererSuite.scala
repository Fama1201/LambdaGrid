package filter

import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class TableFiltererSuite extends AnyFunSuite with Matchers {

  // Setup: Simple test table
  // Row 0: 10
  // Row 1: 20
  // Row 2: 5
  val table = Table.empty
    .putCell(Coordinate(0, 0), NumberCell(10))
    .putCell(Coordinate(1, 0), NumberCell(20))
    .putCell(Coordinate(2, 0), NumberCell(5))

  val filterer = new TableFilterer()

  // --- Success Scenarios ---

  test("TableFilterer should remove rows that do not match the filter") {
    // Rule: Column 0 > 8
    // Should keep: Row 0 (10) and Row 1 (20). Row 2 (5) should be removed.
    val filters = Seq(ValueFilter(0, Gt, 8))

    val result = filterer.apply(table, filters)

    // Verify survivors
    result.getCell(Coordinate(0, 0)) shouldBe NumberCell(10) // Kept
    result.getCell(Coordinate(1, 0)) shouldBe NumberCell(20) // Kept
    result.getCell(Coordinate(2, 0)) shouldBe EmptyCell    // Removed (now empty)
  }

  test("TableFilterer should apply multiple filters (AND logic)") {
    // Rule 1: Column 0 > 8  (Keeps 10 and 20)
    // Rule 2: Column 0 < 15 (Keeps 10 and 5)
    // INTERSECTION (AND): Only 10 should remain.
    val filters = Seq(
      ValueFilter(0, Gt, 8),
      ValueFilter(0, Lt, 15)
    )

    val result = filterer.apply(table, filters)

    result.getCell(Coordinate(0, 0)) shouldBe NumberCell(10) // Kept
    result.getCell(Coordinate(1, 0)) shouldBe EmptyCell    // Removed by Rule 2
    result.getCell(Coordinate(2, 0)) shouldBe EmptyCell    // Removed by Rule 1
  }

  test("TableFilterer should filter empty and non-empty cells correctly") {
    // A1: 10,  A2: (empty), A3: 5
    val tableWithEmpty = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(10))
      // Row 1 (Index 1) is explicitly left empty
      .putCell(Coordinate(2, 0), NumberCell(5))

    // 1. Test --filter-is-empty (Should keep only Row 1)
    val emptyFilter = Seq(EmptyFilter(0))
    val resultEmpty = filterer.apply(tableWithEmpty, emptyFilter)

    resultEmpty.getCell(Coordinate(1, 0)) shouldBe EmptyCell // Empty row persists
    resultEmpty.getCell(Coordinate(0, 0)) shouldBe EmptyCell // Row with 10 removed

    // 2. Test --filter-is-not-empty (Should keep Row 0 and 2)
    val nonEmptyFilter = Seq(NonEmptyFilter(0))
    val resultNonEmpty = filterer.apply(tableWithEmpty, nonEmptyFilter)

    resultNonEmpty.getCell(Coordinate(0, 0)) shouldBe NumberCell(10)
    resultNonEmpty.getCell(Coordinate(1, 0)) shouldBe EmptyCell // Empty row removed
    resultNonEmpty.getCell(Coordinate(2, 0)) shouldBe NumberCell(5)
  }

  // --- Edge Cases ---

  test("TableFilterer should handle empty tables gracefully") {
    val table = Table.empty
    // Filtering an empty table should return an empty table, not crash
    val filters = Seq(ValueFilter(0, Gt, 5))
    val result = filterer.apply(table, filters)

    result.cells shouldBe empty
  }

  test("TableFilterer should ignore non-numeric cells when applying ValueFilter") {
    // If we have text/formula in Col A and ask for "A > 5", text should be filtered out safely.
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=Text")) // A1 is text/formula
      .putCell(Coordinate(1, 0), model.NumberCell(10))       // A2 is 10

    val filters = Seq(ValueFilter(0, Gt, 5)) // A > 5
    val result = filterer.apply(table, filters)

    // A1 should disappear (not > 5, not even a number)
    // A2 should stay
    result.getCell(Coordinate(1, 0)) shouldBe model.NumberCell(10)
    result.cells.size shouldBe 1
  }

  test("TableFilterer should handle chaining multiple filters that eliminate everything") {
    // A > 10 AND A < 5 (Impossible) -> Empty result
    val table = Table.empty.putCell(Coordinate(0, 0), model.NumberCell(7))

    val filters = Seq(
      ValueFilter(0, Gt, 10),
      ValueFilter(0, Lt, 5)
    )
    val result = filterer.apply(table, filters)

    result.cells shouldBe empty
  }

  test("TableFilterer should handle accessing non-existent columns") {
    // Filter by Column Z (index 25) in a table that only has Column A.
    val table = Table.empty.putCell(Coordinate(0, 0), model.NumberCell(10))

    // "Keep if Column Z > 5". Since Z is empty, Z is not > 5. Row eliminated.
    val filters = Seq(ValueFilter(25, Gt, 5))
    val result = filterer.apply(table, filters)

    result.cells shouldBe empty
  }
}