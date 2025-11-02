package model


import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers



class TableSuite extends AnyFunSuite with Matchers {

  test("An empty table should return EmptyCell for any coordinate") {

    val table = Table.empty
    val coord = Coordinate(0, 0)

    table.getCell(coord).shouldBe(EmptyCell)
    table.getCell(Coordinate(5, 5)).shouldBe(EmptyCell)

  }

  test("putCell should add a cell to a table") {

    val table = Table.empty
    val coord = Coordinate.fromString("B2")
    val cell = NumberCell(42)

    val newTable = table.putCell(coord, cell)

    newTable.getCell(coord).shouldBe(cell)
    table.getCell(coord).shouldBe(EmptyCell)


  }

  test("getCell should retrieve the correct cell") {
    // 1. Arrange
    val coordA1 = Coordinate.fromString("A1")
    val cellA1 = NumberCell(10)
    val coordC3 = Coordinate.fromString("C3")
    val cellC3 = FormulaCell("=A1+2")

    val table = Table.empty
      .putCell(coordA1, cellA1)
      .putCell(coordC3, cellC3)

    table.getCell(coordA1).shouldBe(cellA1)
    table.getCell(coordC3).shouldBe(cellC3)
    table.getCell(Coordinate.fromString("B2")).shouldBe(EmptyCell)

  }
}