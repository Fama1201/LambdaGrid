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

  test("CsvFormatter should format table correctly") {
    val formatter = new CsvFormatter(separator = ',')

    // Esperamos:
    // 10,
    // 5,20
    val result = formatter.format(table)

    val expected = "10,\n5,20"
    // Usamos 'trim' para evitar problemas con saltos de línea finales
    result.trim shouldBe expected
  }

  test("CsvFormatter should respect custom separator") {
    val formatter = new CsvFormatter(separator = ';')
    val result = formatter.format(table)

    result.trim shouldBe "10;\n5;20"
  }

  test("MarkdownFormatter should format table with grid") {
    val formatter = new MarkdownFormatter()

    // Markdown espera algo así:
    // | 10 |  |
    // |---|---|   <-- Línea separadora (opcional en algunos parsers, pero estándar)
    // | 5 | 20 |

    val result = formatter.format(table)

    result should include("| 10 |")
    result should include("| 5 | 20 |")
  }
}