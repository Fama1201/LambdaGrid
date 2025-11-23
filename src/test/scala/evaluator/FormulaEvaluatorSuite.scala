package evaluator

import model.ast._
import model.{Table, Coordinate} // Importamos Table aunque esté vacía por ahora
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import parser.FormulaParser


class FormulaEvaluatorSuite extends AnyFunSuite with Matchers {

  val evaluator = new FormulaEvaluator(new FormulaParser())  // Una tabla vacía para pruebas que no requieren celdas
  val emptyTable = Table.empty

  test("Evaluator should return value of NumberLiteral") {
    val ast = NumberLiteral(10)
    // Evaluar "10" debería dar 10
    evaluator.evaluate(ast, emptyTable) shouldBe 10
  }

  test("Evaluator should calculate simple BinaryOperation (+)") {
    // AST representando: 5 + 3
    val ast = BinaryOperation("+", NumberLiteral(5), NumberLiteral(3))

    evaluator.evaluate(ast, emptyTable) shouldBe 8
  }

  test("Evaluator should calculate mixed operations (5 * 2)") {
    val ast = BinaryOperation("*", NumberLiteral(5), NumberLiteral(2))
    evaluator.evaluate(ast, emptyTable) shouldBe 10
  }


  test("Evaluator should resolve CellReference from Table") {
    // 1. Arrange
    // Creamos una tabla que tenga un 10 en A1
    val coordA1 = Coordinate(0, 0) // A1
    val cellA1 = model.NumberCell(10)

    val tableWithData = Table.empty.putCell(coordA1, cellA1)

    // El AST es simplemente una referencia a A1
    val ast = CellReference(coordA1)

    // 2. Act & 3. Assert
    // Al evaluar "A1" en esa tabla, deberíamos obtener 10
    evaluator.evaluate(ast, tableWithData) shouldBe 10
  }

  test("Evaluator should resolve formula with CellReference (A1 + 5)") {
    // 1. Arrange
    val coordA1 = Coordinate(0, 0) // A1
    val tableWithData = Table.empty.putCell(coordA1, model.NumberCell(7))

    // AST para: A1 + 5
    val ast = BinaryOperation("+", CellReference(coordA1), NumberLiteral(5))

    // 2. Act & 3. Assert
    // 7 + 5 = 12
    evaluator.evaluate(ast, tableWithData) shouldBe 12
  }
  test("Evaluator should evaluate chained formulas (A1 -> B1 -> 5)") {
    // A1 = "=B1"
    // B1 = 10
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=B1"))
      .putCell(Coordinate(0, 1), model.NumberCell(10))

    // Evaluamos la fórmula de A1 manualmente (simulando que la parseamos)
    val astA1 = CellReference(Coordinate(0, 0))

    // Al evaluar A1, debe ir a B1 y devolver 10
    evaluator.evaluate(astA1, table) shouldBe 10
  }

  test("Evaluator should detect circular dependencies (A1 -> A1)") {
    // A1 = "=A1" (Ciclo directo)
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=A1"))

    val ast = CellReference(Coordinate(0, 0))

    // Verificamos que lance una excepción
    assertThrows[RuntimeException] {
      evaluator.evaluate(ast, table)
    }
  }

  test("Evaluator should detect indirect cycles (A1 -> B1 -> A1)") {
    // A1 = "=B1"
    // B1 = "=A1"
    val table = Table.empty
      .putCell(Coordinate(0, 0), model.FormulaCell("=B1")) // A1
      .putCell(Coordinate(0, 1), model.FormulaCell("=A1")) // B1

    val ast = CellReference(Coordinate(0, 0)) // Empezamos en A1

    assertThrows[RuntimeException] {
      evaluator.evaluate(ast, table)
    }
  }}