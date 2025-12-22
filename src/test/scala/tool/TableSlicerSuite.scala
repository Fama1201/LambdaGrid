package tool

import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class TableSlicerSuite extends AnyFunSuite with Matchers {

  val slicer = new TableSlicer()

  // --- Success Scenarios ---

  test("TableSlicer should return a sub-table within the specified range") {
    // 1. Arrange: 3x3 Table
    // A1(1) B1(2) C1(3)
    // A2(4) B2(5) C2(6)
    // A3(7) B3(8) C3(9)
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(1))
      .putCell(Coordinate(1, 1), NumberCell(5)) // B2 (Center)
      .putCell(Coordinate(2, 2), NumberCell(9)) // C3 (Bottom Right)

    // Slice from A1 (0,0) to B2 (1,1)
    // C3 (2,2) should be excluded.
    val from = Coordinate(0, 0)
    val to = Coordinate(1, 1)

    // 2. Act
    val result = slicer.slice(table, from, to)

    // 3. Assert
    result.getCell(Coordinate(0, 0)) shouldBe NumberCell(1) // A1 (Inside)
    result.getCell(Coordinate(1, 1)) shouldBe NumberCell(5) // B2 (Inside - Boundary)
    result.getCell(Coordinate(2, 2)) shouldBe EmptyCell     // C3 (Outside)
  }

  test("TableSlicer should handle coordinates regardless of order (normalize Min/Max)") {
    // User might pass "D4" first and "B2" second.
    // Slicer must intelligently determine top-left and bottom-right.
    val table = Table.empty.putCell(Coordinate(1, 1), NumberCell(5)) // B2

    // Inverted range: from C3 to A1
    val result = slicer.slice(table, Coordinate(2, 2), Coordinate(0, 0))

    result.getCell(Coordinate(1, 1)) shouldBe NumberCell(5) // Should still be there
  }

  test("TableSlicer should handle single cell selection (Min == Max)") {
    // Range A1:A1
    val table = Table.empty.putCell(Coordinate(0, 0), NumberCell(1))

    val result = slicer.slice(table, Coordinate(0, 0), Coordinate(0, 0))

    result.getCell(Coordinate(0, 0)) shouldBe NumberCell(1)
  }

  // --- Edge Cases & Robustness ---

  test("TableSlicer should return empty table if range is totally out of bounds") {
    // 1x1 Table. Request range Z100:Z200
    val table = Table.empty.putCell(Coordinate(0, 0), model.NumberCell(10))

    val result = slicer.slice(table, Coordinate(100, 100), Coordinate(200, 200))
    result.cells shouldBe empty
  }

  test("TableSlicer should handle partial intersection (clipping)") {
    // Table from A1 to C3. Request range B2 to Z100 (half inside, half outside)
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.NumberCell(1)) // A1
      .putCell(Coordinate(2, 2), model.NumberCell(9)) // C3

    // Slice from B2 (1,1) to far away
    val result = slicer.slice(table, Coordinate(1, 1), Coordinate(100, 100))

    // A1 is outside (before B2)
    result.getCell(Coordinate(0, 0)) shouldBe model.EmptyCell

    // C3 is inside (after B2)
    result.getCell(Coordinate(2, 2)) shouldBe model.NumberCell(9)
  }

  test("TableSlicer should handle empty tables gracefully") {
    val table = Table.empty
    // Slicing an empty table should result in an empty table, not crash
    val result = slicer.slice(table, Coordinate(0, 0), Coordinate(10, 10))

    result.cells shouldBe empty
  }
}