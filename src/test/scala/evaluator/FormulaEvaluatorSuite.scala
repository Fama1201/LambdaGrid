package evaluator

import model.ast._
import model.{Table, Coordinate, NumberCell, FormulaCell}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import parser.FormulaParser

class FormulaEvaluatorSuite extends AnyFunSuite with Matchers {

  // Dependency Injection: Plug the parser; operators come from Operator ADT by default
  val parser = new FormulaParser()
  val evaluator = new FormulaEvaluator(parser)

  val emptyTable = Table.empty

  // --- SUCCESS SCENARIOS ---

  test("Evaluator should return value of NumberLiteral") {
    // Simple check: Does "10" equal 10?
    val ast = NumberLiteral(10)
    evaluator.evaluate(ast, emptyTable) shouldBe NumberCell(10)
  }

  test("Evaluator should calculate simple BinaryOperation (+)") {
    // 5 + 3 should be 8
    val ast = BinaryOperation(Add, NumberLiteral(5), NumberLiteral(3))
    evaluator.evaluate(ast, emptyTable) shouldBe NumberCell(8)
  }

  test("Evaluator should calculate mixed operations (5 * 2)") {
    // Verifying multiplication
    val ast = BinaryOperation(Mul, NumberLiteral(5), NumberLiteral(2))
    evaluator.evaluate(ast, emptyTable) shouldBe NumberCell(10)
  }

  test("Evaluator should resolve CellReference from Table") {
    // 1. Arrange: Create a table with 10 in cell A1
    val coordA1 = Coordinate(0, 0)
    val cellA1 = model.NumberCell(10)
    val tableWithData = Table.empty.putCell(coordA1, cellA1)

    // 2. Act: Ask for value of A1
    val ast = CellReference(coordA1)

    // 3. Assert: It should fetch the number 10
    evaluator.evaluate(ast, tableWithData) shouldBe NumberCell(10)
  }

  test("Evaluator should resolve formula with CellReference (A1 + 5)") {
    // A1 has 7. Formula is "=A1 + 5". Result should be 12.
    val coordA1 = Coordinate(0, 0)
    val tableWithData = Table.empty.putCell(coordA1, model.NumberCell(7))

    val ast = BinaryOperation(Add, CellReference(coordA1), NumberLiteral(5))

    evaluator.evaluate(ast, tableWithData) shouldBe NumberCell(12)
  }

  test("Evaluator should evaluate chained formulas (A1 -> B1 -> 5)") {
    // A1 refers to B1. B1 holds the number 10.
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=B1"))
      .putCell(Coordinate(0, 1), model.NumberCell(10))

    val astA1 = CellReference(Coordinate(0, 0))

    // Asking for A1 should recursively fetch B1's value
    evaluator.evaluate(astA1, table) shouldBe NumberCell(10)
  }

  test("Evaluator should handle complex mixed operations correctly") {
    val table = Table.empty
    val formula = "=10+2*3-4/2"
    val ast = parser.parse(formula) // 10 + 6 - 2 = 14

    evaluator.evaluate(ast, table) shouldBe NumberCell(14)
  }

  test("Evaluator should perform Integer Division (Truncation)") {
    // In Scala/Java, 7 / 2 is 3, not 3.5.
    val ast = BinaryOperation(Div, NumberLiteral(7), NumberLiteral(2))
    evaluator.evaluate(ast, emptyTable) shouldBe NumberCell(3)
  }

  test("Evaluator should handle Negative Results") {
    // 5 - 10 = -5.
    val ast = BinaryOperation(Sub, NumberLiteral(5), NumberLiteral(10))
    evaluator.evaluate(ast, emptyTable) shouldBe NumberCell(-5)
  }

  // --- FAILURE SCENARIOS & BUSINESS RULES ---

  test("Evaluator should detect circular dependencies (A1 -> A1)") {
    // A1 refers to itself. This is an infinite loop.
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=A1"))

    val ast = CellReference(Coordinate(0, 0))

    // Expect a RuntimeException to stop the loop
    assertThrows[RuntimeException] {
      evaluator.evaluate(ast, table)
    }
  }

  test("Evaluator should detect direct self-reference in complex formula (A1 -> A1 + 5)") {
    // A1 = =A1 + 5.
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=A1+5"))

    val ast = parser.parse("=A1+5")

    assertThrows[RuntimeException] {
      evaluator.evaluate(ast, table)
    }
  }

  test("Evaluator should detect indirect cycles (A1 -> B1 -> A1)") {
    // A longer loop: A1 needs B1, but B1 needs A1.
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=B1"))
      .putCell(Coordinate(0, 1), model.FormulaCell("=A1"))

    val ast = CellReference(Coordinate(0, 0))

    assertThrows[RuntimeException] {
      evaluator.evaluate(ast, table)
    }
  }

  test("Evaluator should handle division by zero with error") {
    // 10 / 0 is illegal. Should throw ArithmeticException.
    val ast = BinaryOperation(Div, NumberLiteral(10), NumberLiteral(0))

    assertThrows[ArithmeticException] {
      evaluator.evaluate(ast, emptyTable)
    }
  }

  test("Evaluator should return EmptyCell when referencing an empty cell (Specification Rule)") {
    // "A plain reference to an empty cell should result in an empty cell."
    val table = Table.empty // A1 is empty
    val ast = CellReference(Coordinate(0, 0)) // =A1

    evaluator.evaluate(ast, table) shouldBe model.EmptyCell
  }

  test("Evaluator should fail when doing math with EmptyCell") {
    // "If an empty cell would be evaluated in an arithmetical operation, this results in an error."
    // =A1 + 5 where A1 is empty
    val table = Table.empty
    val ast = BinaryOperation(Add, CellReference(Coordinate(0, 0)), NumberLiteral(5))

    assertThrows[Exception] {
      evaluator.evaluate(ast, table)
    }
  }

  test("Evaluator should propagate errors in nested formulas") {
    // A1 = 10 / 0 (Error)
    // B1 = A1 + 5 (Should fail because A1 failed)
    val ast = BinaryOperation(Add,
      BinaryOperation(Div, NumberLiteral(10), NumberLiteral(0)),
      NumberLiteral(5)
    )

    assertThrows[ArithmeticException] {
      evaluator.evaluate(ast, emptyTable)
    }
  }

  test("Evaluator should fail if referenced formula is malformed") {
    // A1 = "=+" (Invalid formula)
    // B1 = "=A1 + 5"
    // Evaluating B1 attempts to evaluate A1, parsing A1 fails, exception propagates.
    val table = Table.empty
      .putCell(Coordinate(0, 0), FormulaCell("=+"))

    val ast = BinaryOperation(Add, CellReference(Coordinate(0, 0)), NumberLiteral(5))

    assertThrows[Exception] {
      evaluator.evaluate(ast, table)
    }
  }

  test("Evaluator should fail on Indirect Math with Empty Cell") {
    // A1 = (Empty)
    // B1 = =A1  -> This evaluates to EmptyCell (Correct)
    // C1 = =B1 + 5 -> This should fail, because B1 resolves to Empty, not a Number.
    val table = Table.empty
      .putCell(Coordinate(1, 0), FormulaCell("=A1")) // B1

    val ast = BinaryOperation(Add, CellReference(Coordinate(1, 0)), NumberLiteral(5))

    assertThrows[Exception] {
      evaluator.evaluate(ast, table)
    }
  }
}