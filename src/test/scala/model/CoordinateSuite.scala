package model

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class CoordinateSuite extends AnyFunSuite with Matchers {
  test("Coordinates should store row and column correctly") {
    val coord = Coordinate(row = 2, col = 1)
    coord.row shouldBe 2
    coord.col shouldBe 1
  }


  test("Coordinate.fromString should parse 'A1' correctly") {
    // "A1" es Fila 0, Columna 0
    val coord = Coordinate.fromString("A1")

    // ASÍ ES EL CAMBIO:
    coord.shouldBe(Coordinate(row = 0, col = 0))
  }

  test("Coordinate.fromString should parse 'C4' correctly") {
    // "C" es la 3ra letra (col=2)
    // "4" es la 4ta fila (row=3)
    val coord = Coordinate.fromString("C4")
    coord shouldBe Coordinate(row = 3, col = 2)
  }

  test("Coordinate.fromString should parse 'AA1' correctly") {
    // 'Z' es 25, 'AA' es 26
    val coord = Coordinate.fromString("AA1")
    coord shouldBe Coordinate(row = 0, col = 26)
  }

}