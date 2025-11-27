package tool

import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class TableSlicerSuite extends AnyFunSuite with Matchers {

  val slicer = new TableSlicer()

  test("TableSlicer should return a sub-table within the range") {
    // 1. Arrange: Tabla de 3x3
    // A1(1) B1(2) C1(3)
    // A2(4) B2(5) C2(6)
    // A3(7) B3(8) C3(9)
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(1))
      .putCell(Coordinate(1, 1), NumberCell(5)) // B2 (Centro)
      .putCell(Coordinate(2, 2), NumberCell(9)) // C3 (Esquina final)

    // Queremos recortar desde A1 (0,0) hasta B2 (1,1)
    // C3 (2,2) debería desaparecer.
    val from = Coordinate(0, 0)
    val to = Coordinate(1, 1)

    // 2. Act
    val result = slicer.slice(table, from, to)

    // 3. Assert
    result.getCell(Coordinate(0, 0)) shouldBe NumberCell(1) // A1 (Dentro)
    result.getCell(Coordinate(1, 1)) shouldBe NumberCell(5) // B2 (Dentro - borde)
    result.getCell(Coordinate(2, 2)) shouldBe EmptyCell     // C3 (Fuera)
  }

  test("TableSlicer should handle coordinates regardless of order (TopLeft vs BottomRight)") {
    // A veces el usuario pone "D4" primero y "B2" después.
    // El slicer debe ser inteligente y calcular el min/max.
    val table = Table.empty.putCell(Coordinate(1, 1), NumberCell(5)) // B2

    // Rango invertido: desde C3 hasta A1
    val result = slicer.slice(table, Coordinate(2, 2), Coordinate(0, 0))

    result.getCell(Coordinate(1, 1)) shouldBe NumberCell(5) // Debería seguir ahí
  }
}