package filter

import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class FilterSuite extends AnyFunSuite with Matchers {

  // --- Success Scenarios ---

  test("ValueFilter should keep rows matching the condition (> 10)") {
    // 1. Arrange
    // Table:
    // Row 0: A=5  (Should be dropped)
    // Row 1: A=15 (Should be kept)
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(5))
      .putCell(Coordinate(1, 0), NumberCell(15))

    // Filter: Column A (index 0) > 10
    val filter = ValueFilter(colIndex = 0, comparator = Gt, value = 10)

    // 2. Act & 3. Assert
    filter.keep(table, 0) shouldBe false
    filter.keep(table, 1) shouldBe true
  }

  test("ValueFilter should handle equality (==)") {
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(5))

    val filter = ValueFilter(0, Eq, 5)

    filter.keep(table, 0) shouldBe true
  }

  test("ValueFilter should handle inequality (!=)") {
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(5))

    val filter = ValueFilter(0, Ne, 10)

    filter.keep(table, 0) shouldBe true
  }

  test("EmptyFilter should only keep rows with empty cells in the target column") {
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(1)) // Row 0: Has value (Drop)
    // Row 1: Is empty (Keep)

    val filter = EmptyFilter(0) // Filter if col 0 is empty

    filter.keep(table, 0) shouldBe false
    filter.keep(table, 1) shouldBe true
  }

  test("NonEmptyFilter should remove rows with empty cells") {
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(1)) // Row 0: Value (Keep)
    // Row 1: Empty (Drop)

    val filter = NonEmptyFilter(0)

    filter.keep(table, 0) shouldBe true
    filter.keep(table, 1) shouldBe false
  }

  // --- Edge Cases & Type Safety ---

  test("ValueFilter should return false for Non-Number cells (Formula)") {
    // Robustness check: comparing a FormulaCell with an Int should safely fail, not crash.
    // Logic: Formula != Number, so condition is false.
    val table = Table.empty
      .putCell(Coordinate(0, 0), FormulaCell("=A1"))

    val filter = ValueFilter(0, Gt, 5)

    filter.keep(table, 0) shouldBe false
  }

  test("ValueFilter should return false for Empty cells") {
    // Logic: Empty cell is not a number, so it cannot be > 5.
    val table = Table.empty // Row 0 is implicitly empty

    val filter = ValueFilter(0, Gt, 5)

    filter.keep(table, 0) shouldBe false
  }

  test("EmptyFilter should return true for out-of-bounds columns") {
    // If we check if Column 99 is empty (and it doesn't exist), it IS empty.
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(10))

    val filter = EmptyFilter(99)

    filter.keep(table, 0) shouldBe true
  }
}