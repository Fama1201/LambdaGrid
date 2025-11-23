package evaluator

import model.ast._
import model.Table

class FormulaEvaluator {

  /**
   * Calcula el valor entero de una expresión AST.
   * * @param expr El nodo del árbol a evaluar (Expression)
   * @param table La tabla (necesaria para buscar referencias a celdas)
   * @return El resultado entero
   */
  def evaluate(expr: Expression, table: Table): Int = {
    expr match {
      // CASO BASE 1: Si es un número, devolvemos su valor.
      case NumberLiteral(value) => value

      // CASO RECURSIVO: Si es una operación...
      case BinaryOperation(op, left, right) =>
        // 1. Evaluamos el lado izquierdo (Recursión) 🔄
        val leftValue = evaluate(left, table)
        // 2. Evaluamos el lado derecho (Recursión) 🔄
        val rightValue = evaluate(right, table)

        // 3. Aplicamos la matemática
        op match {
          case "+" => leftValue + rightValue
          case "-" => leftValue - rightValue
          case "*" => leftValue * rightValue
          case "/" =>
            if (rightValue == 0) throw new ArithmeticException("Division by zero")
            else leftValue / rightValue
          case _ => throw new IllegalArgumentException(s"Unknown operator: $op")
        }

      // CASO BASE 2: Referencias a celdas
      case CellReference(coord) =>
        // ¡Todavía no implementamos esto!
        // Lo dejaremos pendiente para el siguiente ciclo de TDD.
        0
    }
  }
}