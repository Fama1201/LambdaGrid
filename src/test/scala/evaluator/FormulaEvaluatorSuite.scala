package evaluator

import model.ast._
import model.{Table, Coordinate, NumberCell} // Importamos NumberCell para las comparaciones
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import parser.FormulaParser

class FormulaEvaluatorSuite extends AnyFunSuite with Matchers {

  val evaluator = new FormulaEvaluator(new FormulaParser())
  val emptyTable = Table.empty

  test("Evaluator should return value of NumberLiteral") {
    val ast = NumberLiteral(10)
    // CORRECCIÓN: Ahora esperamos un NumberCell, no un Int pelado
    evaluator.evaluate(ast, emptyTable) shouldBe NumberCell(10)
  }

  test("Evaluator should calculate simple BinaryOperation (+)") {
    // 5 + 3 = 8
    val ast = BinaryOperation("+", NumberLiteral(5), NumberLiteral(3))
    evaluator.evaluate(ast, emptyTable) shouldBe NumberCell(8)
  }

  test("Evaluator should calculate mixed operations (5 * 2)") {
    val ast = BinaryOperation("*", NumberLiteral(5), NumberLiteral(2))
    evaluator.evaluate(ast, emptyTable) shouldBe NumberCell(10)
  }

  test("Evaluator should resolve CellReference from Table") {
    // 1. Arrange
    val coordA1 = Coordinate(0, 0)
    val cellA1 = model.NumberCell(10)
    val tableWithData = Table.empty.putCell(coordA1, cellA1)

    val ast = CellReference(coordA1)

    // 2. Act & 3. Assert
    evaluator.evaluate(ast, tableWithData) shouldBe NumberCell(10)
  }

  test("Evaluator should resolve formula with CellReference (A1 + 5)") {
    // 1. Arrange
    val coordA1 = Coordinate(0, 0)
    val tableWithData = Table.empty.putCell(coordA1, model.NumberCell(7))

    // A1 + 5 -> 7 + 5 = 12
    val ast = BinaryOperation("+", CellReference(coordA1), NumberLiteral(5))

    // 2. Act & 3. Assert
    evaluator.evaluate(ast, tableWithData) shouldBe NumberCell(12)
  }

  test("Evaluator should evaluate chained formulas (A1 -> B1 -> 5)") {
    // A1 = "=B1", B1 = 10
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=B1"))
      .putCell(Coordinate(0, 1), model.NumberCell(10))

    val astA1 = CellReference(Coordinate(0, 0))

    // Al evaluar A1, debe ir a B1 y devolver NumberCell(10)
    evaluator.evaluate(astA1, table) shouldBe NumberCell(10)
  }

  test("Evaluator should detect circular dependencies (A1 -> A1)") {
    // A1 = "=A1"
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=A1"))

    val ast = CellReference(Coordinate(0, 0))

    assertThrows[RuntimeException] {
      evaluator.evaluate(ast, table)
    }
  }

  test("Evaluator should detect indirect cycles (A1 -> B1 -> A1)") {
    // A1 = "=B1", B1 = "=A1"
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=B1"))
      .putCell(Coordinate(0, 1), model.FormulaCell("=A1"))

    val ast = CellReference(Coordinate(0, 0))

    assertThrows[RuntimeException] {
      evaluator.evaluate(ast, table)
    }
  }
  test("Evaluator should handle division by zero with error") {
    // 10 / 0
    val ast = BinaryOperation("/", NumberLiteral(10), NumberLiteral(0))

    // Dependiendo de cómo lo manejamos en el código final:
    // Si decidimos lanzar excepción:
    assertThrows[ArithmeticException] {
      evaluator.evaluate(ast, emptyTable)
    }
  }
}