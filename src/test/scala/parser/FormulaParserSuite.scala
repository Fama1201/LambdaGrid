package parser


import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import model.ast._


class FormulaParserSuite extends AnyFunSuite with Matchers{

  val parser = new FormulaParser()


  test("Parser should parse a simple number literal") {

    // arrange
    val formulaText = "=5"

    // The "parse" should convert the string in one object
    val ast = parser.parse(formulaText)

    //Asser, the result should be an object "NumberLiteral = 5"

    ast.shouldBe(NumberLiteral(5))

  }

  test("Parser should parse a binary operation '5+A1'") {
    // 1. Arrange
    val formulaText = "=5+A1"

    // 2. Act
    val ast = parser.parse(formulaText)

    // 3. Assert
    // Esperamos un objeto BinaryOperation que tenga:
    // - Operador: "+"
    // - Izquierda: NumberLiteral(5)
    // - Derecha: CellReference(A1)
    ast.shouldBe(
      BinaryOperation(
        "+",
        NumberLiteral(5),
        CellReference(Coordinate(0, 0)) // A1
      )
    )
  }

}