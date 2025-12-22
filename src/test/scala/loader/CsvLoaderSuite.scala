package loader

import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class CsvLoaderSuite extends AnyFunSuite with Matchers {

  val csvLoader = new CsvLoader(separator = ',')

  // --- Success Scenarios ---

  test("CsvLoader should parse a simple 2x2 grid correctly") {
    val fileContent = Seq(
      "1,2",
      "3,4"
    )

    val table = csvLoader.parse(fileContent)

    table.getCell(Coordinate(0, 0)) shouldBe NumberCell(1)
    table.getCell(Coordinate(0, 1)) shouldBe NumberCell(2)
    table.getCell(Coordinate(1, 0)) shouldBe NumberCell(3)
    table.getCell(Coordinate(1, 1)) shouldBe NumberCell(4)
  }

  test("CsvLoader should parse all expected cell types") {
    // 10 -> Number
    // =A1+B1 -> Formula
    // text -> EmptyCell (Current implementation fallback)
    val fileContent = Seq(
      "10,=A1+B1,some_text"
    )

    val table = csvLoader.parse(fileContent)

    table.getCell(Coordinate(0, 0)) shouldBe NumberCell(10)
    table.getCell(Coordinate(0, 1)) shouldBe FormulaCell("=A1+B1")
    table.getCell(Coordinate(0, 2)) shouldBe EmptyCell
  }

  test("CsvLoader should respect a different separator") {
    // Arrange
    val loaderSemicolon = new CsvLoader(separator = ';')
    val fileContent = Seq("1;=A2;3")

    // Act
    val table = loaderSemicolon.parse(fileContent)

    // Assert
    table.getCell(Coordinate(0, 0)) shouldBe NumberCell(1)
    table.getCell(Coordinate(0, 1)) shouldBe FormulaCell("=A2")
    table.getCell(Coordinate(0, 2)) shouldBe NumberCell(3)
  }

  // --- Edge Cases & Robustness ---

  test("CsvLoader should handle empty files gracefully") {
    val content = Seq.empty[String]
    val table = csvLoader.parse(content)
    table.cells shouldBe empty
  }

  test("CsvLoader should trim whitespace from numbers") {
    // " 10 ", " 20 " -> 10, 20
    val content = Seq(" 10 ,  20 ")
    val table = csvLoader.parse(content)

    table.getCell(Coordinate(0, 0)) shouldBe NumberCell(10)
    table.getCell(Coordinate(0, 1)) shouldBe NumberCell(20)
  }

  test("CsvLoader should handle jagged rows (different lengths)") {
    // Row 0 has 3 cols, Row 1 has 2 cols.
    val content = Seq(
      "1, 2, 3",
      "4, 5" // Missing 3rd column
    )
    val table = csvLoader.parse(content)

    table.getCell(Coordinate(0, 2)) shouldBe NumberCell(3)
    // The missing cell implicitly becomes EmptyCell when accessed
    table.getCell(Coordinate(1, 2)) shouldBe EmptyCell
  }

  test("CsvLoader should handle multiple empty lines") {
    val content = Seq(
      "1,2",
      "", // Empty line
      "", // Another empty line
      "3,4"
    )
    val table = csvLoader.parse(content)

    // Row 0 is present
    table.getCell(Coordinate(0, 0)) shouldBe NumberCell(1)

    // Depending on implementation, empty lines usually just increment row index
    // or produce empty rows. Assuming line index maps to row index:
    table.getCell(Coordinate(3, 0)) shouldBe NumberCell(3)
  }

  test("CsvLoader should treat non-numeric text as EmptyCell (Parsing Logic Check)") {
    // Current logic: Try(toInt).getOrElse(EmptyCell).
    // So "hello" becomes EmptyCell. This test documents that decision.
    val content = Seq("hello,world")
    val table = csvLoader.parse(content)

    table.getCell(Coordinate(0, 0)) shouldBe EmptyCell
    table.getCell(Coordinate(0, 1)) shouldBe EmptyCell
  }

  test("CsvLoader should handle Integer Overflow by returning EmptyCell") {
    // "9999999999" fits in Long but not in Int.
    // parser logic uses .toInt, which will throw/fail, so it should fallback to EmptyCell.
    val content = Seq("9999999999")
    val table = csvLoader.parse(content)

    table.getCell(Coordinate(0, 0)) shouldBe EmptyCell
  }
}