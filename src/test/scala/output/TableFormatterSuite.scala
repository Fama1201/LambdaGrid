package output

import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class TableFormatterSuite extends AnyFunSuite with Matchers {

  // Preparamos una tabla de 2x2
  // A1: 10   B1: (vacio)
  // A2: 5    B2: 20
  val table = Table.empty
    .putCell(Coordinate(0, 0), NumberCell(10))
    .putCell(Coordinate(1, 0), NumberCell(5))
    .putCell(Coordinate(1, 1), NumberCell(20))

  test("CsvFormatter should format table correctly (no headers)") {
    val formatter = new CsvFormatter(separator = ',')

    // Ahora pasamos 'false' para showHeaders
    val result = formatter.format(table, false)

    val expected = "10,\n5,20"
    result.trim.shouldBe(expected)
  }

  test("CsvFormatter should respect custom separator") {
    val formatter = new CsvFormatter(separator = ';')
    val result = formatter.format(table, false)

    result.trim.shouldBe("10;\n5;20")
  }

  test("MarkdownFormatter should format table with grid") {
    val formatter = new MarkdownFormatter()

    // Probamos sin headers primero
    val result = formatter.format(table, false)

    // Usamos sintaxis de punto para evitar warnings
    result.should(include("| 10 |"))
    result.should(include("| 5 | 20 |"))
  }

  test("MarkdownFormatter should include headers when requested") {
    val formatter = new MarkdownFormatter()

    // Probamos CON headers (true)
    val result = formatter.format(table, true)

    // Debería tener la fila de letras A, B...
    result.should(include("| A | B |"))
    // Debería tener los números de fila 1, 2...
    result.should(include("| 1 | 10 |"))
  }
}