package parser

import model.ast._
import model.Coordinate
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class FormulaParserSuite extends AnyFunSuite with Matchers {

  // Setup: Default parser with standard operators
  val parser = new FormulaParser()

  // --- Success Scenarios ---

  test("FormulaParser should parse simple number literal") {
    parser.parse("=123") shouldBe NumberLiteral(123)
  }

  test("FormulaParser should parse cell reference") {
    parser.parse("=A1") shouldBe CellReference(Coordinate(0, 0))
  }

  test("FormulaParser should parse binary operation (+)") {
    parser.parse("=1+2") shouldBe BinaryOperation(Add, NumberLiteral(1), NumberLiteral(2))
  }

  test("FormulaParser should parse binary operation with references") {
    parser.parse("=A1*B2") shouldBe BinaryOperation(Mul, CellReference(Coordinate(0, 0)), CellReference(Coordinate(1, 1)))
  }

  test("FormulaParser should respect operator precedence (Multiplication over Addition)") {
    // 2 + 3 * 4 should be 2 + (3 * 4), NOT (2 + 3) * 4
    val expression = parser.parse("=2+3*4")
    expression shouldBe BinaryOperation(
      Add,
      NumberLiteral(2),
      BinaryOperation(Mul, NumberLiteral(3), NumberLiteral(4))
    )
  }

  test("FormulaParser should respect Left-Associativity (Subtraction logic)") {
    // 10 - 5 - 2 should be (10 - 5) - 2 = 3.
    // If parsed right-associatively, it would be 10 - (5 - 2) = 7 (Wrong).
    val expression = parser.parse("=10-5-2")
    expression shouldBe BinaryOperation(
      Sub,
      BinaryOperation(Sub, NumberLiteral(10), NumberLiteral(5)),
      NumberLiteral(2)
    )
  }

  test("FormulaParser should handle nested operators with same precedence") {
    // 10 / 2 * 5 -> (10 / 2) * 5 (Left to Right)
    val expression = parser.parse("=10/2*5")
    expression shouldBe BinaryOperation(
      Mul,
      BinaryOperation(Div, NumberLiteral(10), NumberLiteral(2)),
      NumberLiteral(5)
    )
  }

  test("FormulaParser should handle whitespace gracefully") {
    // Weird spacing should not break the parser
    parser.parse("=  10   + 5 ") shouldBe BinaryOperation(Add, NumberLiteral(10), NumberLiteral(5))
  }

  // --- Edge Cases & Failure Scenarios ---

  test("FormulaParser should fail on unknown operator if restricted") {
    // Parser that only supports Add
    val limitedParser = new FormulaParser(Seq(Add))
    assertThrows[IllegalArgumentException] {
      limitedParser.parse("=1-2")
    }
  }

  test("FormulaParser should fail on empty formula content") {
    assertThrows[IllegalArgumentException] {
      parser.parse("=")
    }
  }

  test("FormulaParser should fail on incomplete expression (Trailing operator)") {
    // "1+" is invalid
    assertThrows[IllegalArgumentException] {
      parser.parse("=1+")
    }
  }

  test("FormulaParser should fail on incomplete expression (Leading operator)") {
    // "+1" is invalid in this simplified grammar
    assertThrows[IllegalArgumentException] {
      parser.parse("=+1")
    }
  }

  test("FormulaParser should fail on malformed cell reference inside formula") {
    // "1 + A1A" -> A1A is invalid, parser should delegate to Coordinate check and fail
    assertThrows[IllegalArgumentException] {
      parser.parse("=1+A1A")
    }
  }
  test("FormulaParser should fail completely on invalid tokens (neither number nor coordinate)") {
    // "123Bad" falla toInt y falla Coordinate.fromString
    val error = intercept[IllegalArgumentException] {
      parser.parse("=123Bad")
    }
    error.getMessage should include("Invalid expression")
  }
}