package model

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class TableSuite extends AnyFunSuite with Matchers {

  // --- Success Scenarios ---

  test("An empty table should return EmptyCell for any coordinate") {
    val table = Table.empty
    val coord = Coordinate(0, 0)

    // Null Object Pattern: Missing keys return EmptyCell, not null.
    table.getCell(coord) shouldBe EmptyCell
    table.getCell(Coordinate(5, 5)) shouldBe EmptyCell
  }

  test("putCell should add a cell to the table") {
    val table = Table.empty
    val coord = Coordinate.fromString("B2")
    val cell = NumberCell(42)

    val newTable = table.putCell(coord, cell)

    newTable.getCell(coord) shouldBe cell
  }

  test("getCell should retrieve the correct existing cell") {
    // Arrange
    val coordA1 = Coordinate.fromString("A1")
    val cellA1 = NumberCell(10)
    val coordC3 = Coordinate.fromString("C3")
    val cellC3 = FormulaCell("=A1+2")

    val table = Table.empty
      .putCell(coordA1, cellA1)
      .putCell(coordC3, cellC3)

    // Act & Assert
    table.getCell(coordA1) shouldBe cellA1
    table.getCell(coordC3) shouldBe cellC3
    // Querying a gap (B2) should return EmptyCell
    table.getCell(Coordinate.fromString("B2")) shouldBe EmptyCell
  }

  test("putCell should update (overwrite) an existing cell") {
    val coord = Coordinate(0, 0)
    val table = Table.empty.putCell(coord, NumberCell(10))

    // Overwrite A1 with 99
    val updatedTable = table.putCell(coord, NumberCell(99))

    updatedTable.getCell(coord) shouldBe NumberCell(99)
  }

  // --- Immutability & Edge Cases ---

  test("Table should be immutable (putCell does not modify original table)") {
    // This is CRITICAL for the project requirements.
    val table = Table.empty
    val coord = Coordinate.fromString("B2")
    val cell = NumberCell(42)

    // Act: Create a new version of the table
    val newTable = table.putCell(coord, cell)

    // Assert: New table has the data
    newTable.getCell(coord) shouldBe cell

    // Assert: Old table remains empty (Side-effect free)
    table.getCell(coord) shouldBe EmptyCell
  }

  test("Table should handle large coordinates gracefully") {
    // Ensuring Map performance/hashing works with high indices
    val coord = Coordinate(100000, 100000)
    val table = Table.empty.putCell(coord, NumberCell(1))

    table.getCell(coord) shouldBe NumberCell(1)
  }
}