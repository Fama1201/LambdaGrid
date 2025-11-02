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
}