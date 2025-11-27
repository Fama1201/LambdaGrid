package evaluator

import model.ast._
import model.{Table, Coordinate, NumberCell, FormulaCell}
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import parser.FormulaParser

class FormulaEvaluatorSuite extends AnyFunSuite with Matchers {

  // TEST SETUP
  // Since we removed hardcoded math from the Evaluator, we need to provide
  // the operations map here for testing. It mimics what Main does.
  val standardOps: Map[String, (Int, Int) => Int] = Map(
    "+" -> (_ + _),
    "-" -> (_ - _),
    "*" -> (_ * _),
    "/" -> ((a, b) => if (b == 0) throw new ArithmeticException("Division by zero") else a / b)
  )

  val supportedChars = Set('+', '-', '*', '/')

  // Dependency Injection: Plug the parser and ops into the evaluator.
  val parser = new FormulaParser(supportedChars)
  val evaluator = new FormulaEvaluator(parser, standardOps)

  val emptyTable = Table.empty

  // --- TESTS ---

  test("Evaluator should return value of NumberLiteral") {
    // Simple check: Does "10" equal 10?
    val ast = NumberLiteral(10)
    evaluator.evaluate(ast, emptyTable) shouldBe NumberCell(10)
  }

  test("Evaluator should calculate simple BinaryOperation (+)") {
    // 5 + 3 should be 8
    val ast = BinaryOperation("+", NumberLiteral(5), NumberLiteral(3))
    evaluator.evaluate(ast, emptyTable) shouldBe NumberCell(8)
  }

  test("Evaluator should calculate mixed operations (5 * 2)") {
    // Just verifying another operator to be sure
    val ast = BinaryOperation("*", NumberLiteral(5), NumberLiteral(2))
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

    val ast = BinaryOperation("+", CellReference(coordA1), NumberLiteral(5))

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

  test("Evaluator should detect circular dependencies (A1 -> A1)") {
    // A1 refers to itself. This is an infinite loop.
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=A1"))

    val ast = CellReference(Coordinate(0, 0))

    // Expect a crash (RuntimeException) to stop the loop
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
    val ast = BinaryOperation("/", NumberLiteral(10), NumberLiteral(0))

    assertThrows[ArithmeticException] {
      evaluator.evaluate(ast, emptyTable)
    }
  }
}