package loader

import model.{Table, Coordinate, NumberCell}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class TableLoaderSuite extends AnyFunSuite with Matchers {

  // --- Mocks / Stubs for Isolation Testing ---
  // We define simple implementations here to test the Loader logic purely.

  class StubInputSource(data: Seq[String]) extends InputSource {
    override def readLines(): Seq[String] = data
  }

  class StubTableFormat extends TableFormat {
    override def parse(lines: Seq[String]): Table = {
      // Dummy parser: Creates a table with a single cell containing the number of lines
      val table = Table.empty
      if (lines.nonEmpty) {
        table.putCell(Coordinate(0, 0), NumberCell(lines.size))
      } else {
        table
      }
    }
  }

  // --- Tests ---

  test("GenericTableLoader should correctly pass data from Source to Format") {
    // 1. Arrange
    val rawData = Seq("Line 1", "Line 2", "Line 3")
    val source = new StubInputSource(rawData)
    val format = new StubTableFormat()

    val loader = new GenericTableLoader(format)

    // 2. Act
    val resultTable = loader.load(source)

    // 3. Assert
    // Our StubFormat puts the line count (3) into cell A1.
    // If this works, it means GenericTableLoader successfully connected the two components.
    resultTable.getCell(Coordinate(0, 0)) shouldBe NumberCell(3)
  }

  test("GenericTableLoader should handle empty source") {
    val source = new StubInputSource(Seq.empty)
    val format = new StubTableFormat()
    val loader = new GenericTableLoader(format)

    val resultTable = loader.load(source)

    resultTable.cells shouldBe empty
  }
}