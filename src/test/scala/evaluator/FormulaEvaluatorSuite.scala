package evaluator

import model.ast._
import model.{Table, Coordinate} // Importamos Table aunque esté vacía por ahora
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class FormulaEvaluatorSuite extends AnyFunSuite with Matchers {

  val evaluator = new FormulaEvaluator()
  // Una tabla vacía para pruebas que no requieren celdas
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
}