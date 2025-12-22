package output

import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class TableFormatterSuite extends AnyFunSuite with Matchers {

  // Setup: Standard 2x2 Table with a gap
  // A1: 10   B1: (empty)
  // A2: 5    B2: 20
  val table = Table.empty
    .putCell(Coordinate(0, 0), NumberCell(10))
    .putCell(Coordinate(1, 0), NumberCell(5))
    .putCell(Coordinate(1, 1), NumberCell(20))

  // --- Success Scenarios ---

  test("CsvFormatter should format table correctly (no headers)") {
    val formatter = new CsvFormatter(separator = ',')

    val result = formatter.format(table, showHeaders = false)

    // A1(10), B1(empty) -> "10,"
    // A2(5),  B2(20)    -> "5,20"
    val expected = "10,\n5,20"
    result.trim shouldBe expected
  }

  test("CsvFormatter should respect custom separator") {
    val formatter = new CsvFormatter(separator = ';')
    val result = formatter.format(table, showHeaders = false)

    result.trim shouldBe "10;\n5;20"
  }

  test("MarkdownFormatter should format table with grid syntax") {
    val formatter = new MarkdownFormatter()

    val result = formatter.format(table, showHeaders = false)

    // Using partial matching because whitespace in markdown tables can vary
    result should include("| 10 |")
    result should include("| 5 | 20 |")
  }

  test("MarkdownFormatter should include headers when requested") {
    val formatter = new MarkdownFormatter()

    val result = formatter.format(table, showHeaders = true)

    // Should include column headers A, B...
    result should include("| A | B |")
    // Should include row numbers 1, 2...
    result should include("| 1 | 10 |")
  }

  test("TableFormatter should respect showHeaders=false") {
    val simpleTable = Table.empty.putCell(Coordinate(0, 0), model.NumberCell(1))
    val formatter = new CsvFormatter(',')

    val output = formatter.format(simpleTable, showHeaders = false)

    // Should not contain column letter A
    output should not include "A"
    output.trim shouldBe "1"
  }

  // --- Edge Cases & Robustness ---

  test("CsvFormatter should handle sparse tables (tables with gaps)") {
    // A1 has data, C1 has data, but B1 is empty.
    // CSV should maintain column alignment: valA,,valC
    val sparseTable = Table.empty
      .putCell(Coordinate(0, 0), model.NumberCell(1))
      .putCell(Coordinate(0, 2), model.NumberCell(3))

    val formatter = new CsvFormatter(',')
    val output = formatter.format(sparseTable, showHeaders = false)

    output.trim shouldBe "1,,3"
  }

  test("TableFormatter should return empty string for completely empty table") {
    // If the table object has no cells, we cannot determine dimensions.
    // The output should be empty, avoiding crashes or weird artifacts.
    val emptyTable = Table.empty
    val formatter = new CsvFormatter(',')

    val output = formatter.format(emptyTable, showHeaders = true)
    output shouldBe ""
  }

  test("MarkdownFormatter should handle single-cell tables correctly") {
    // Edge case: Minimum viable table size (1x1)
    val singleCellTable = Table.empty.putCell(Coordinate(0, 0), model.NumberCell(1))
    val formatter = new MarkdownFormatter()

    val output = formatter.format(singleCellTable, showHeaders = true)

    // Verify structural integrity
    output should include("|   | A |")
    output should include("|---|---|")
    output should include("| 1 | 1 |")
  }
}