package loader


import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class CsvLoaderSuite extends AnyFunSuite with Matchers{

  val csvLoader = new CsvLoader(separator = ',')

  test("CsvLoader should parse a simple 2x2 grid correctly"){
    val fileContent = Seq(
      "1,2",
      "3,4"
    )


    val table =csvLoader.parse(fileContent)

    table.getCell(Coordinate(0, 0)).shouldBe(NumberCell(1))
    table.getCell(Coordinate(0, 1)).shouldBe(NumberCell(2))
    table.getCell(Coordinate(1, 0)).shouldBe(NumberCell(3))
    table.getCell(Coordinate(1, 1)).shouldBe(NumberCell(4))
  }

  test("CsvLoader should parse all cell types"){


    val fileContent=Seq(


      "10,=A1+B1,texto_que_no_es_numero_ni_formula",
    ""
    )

    val table = csvLoader.parse(fileContent)


    table.getCell(Coordinate(0, 0)).shouldBe(NumberCell(10))
    table.getCell(Coordinate(0, 1)).shouldBe(FormulaCell("=A1+B1"))
    table.getCell(Coordinate(0, 2)).shouldBe(EmptyCell) //
    table.getCell(Coordinate(1, 0)).shouldBe(EmptyCell) // empty cell
  }


  test("CsvLoader should respect a different separator") {
    // 1. Arrange
    val loaderSemicolon = new CsvLoader(separator = ';')
    val fileContent = Seq("1;=A2;3")

    // 2. Act
    val table = loaderSemicolon.parse(fileContent)

    // 3. Assert
    table.getCell(Coordinate(0, 0)).shouldBe(NumberCell(1))
    table.getCell(Coordinate(0, 1)).shouldBe(FormulaCell("=A2"))
    table.getCell(Coordinate(0, 2)).shouldBe(NumberCell(3))


  }
  test("CsvLoader should handle empty files gracefully") {
    val content = Seq.empty[String]
    val table = csvLoader.parse(content)
    table.cells shouldBe empty
  }
}
