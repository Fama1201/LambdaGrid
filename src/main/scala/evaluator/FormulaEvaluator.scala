package evaluator

import model.ast._
import model.{Table, Coordinate, Cell, NumberCell, FormulaCell, EmptyCell}
import parser.FormulaParser

class FormulaEvaluator(parser: FormulaParser) {

  // CAMBIO: Ahora retornamos 'Cell' en lugar de 'Int'
  def evaluate(expr: Expression, table: Table, visited: Set[Coordinate] = Set.empty): Cell = {
    expr match {
      case NumberLiteral(value) => NumberCell(value)

      case BinaryOperation(op, left, right) =>
        val leftCell = evaluate(left, table, visited)
        val rightCell = evaluate(right, table, visited)

        // Función auxiliar para extraer el valor o fallar si es vacío
        def extractValue(c: Cell): Int = c match {
          case NumberCell(v) => v
          case EmptyCell => throw new ArithmeticException("Invalid operation on empty cell")
          case FormulaCell(s) => throw new RuntimeException(s"Unexpected formula in evaluation: $s")
        }

        val leftValue = extractValue(leftCell)
        val rightValue = extractValue(rightCell)

        val result = op match {
          case "+" => leftValue + rightValue
          case "-" => leftValue - rightValue
          case "*" => leftValue * rightValue
          case "/" =>
            if (rightValue == 0) throw new ArithmeticException("Division by zero")
            else leftValue / rightValue
          case _ => throw new IllegalArgumentException(s"Unknown operator: $op")
        }
        NumberCell(result)

      case CellReference(coord) =>
        if (visited.contains(coord)) throw new RuntimeException(s"Cyclic dependency detected at ${coord}")

        val cell = table.getCell(coord)
        cell match {
          case NumberCell(v) => NumberCell(v)
          case EmptyCell => EmptyCell // Requisito: Referencia a vacío devuelve vacío
          case FormulaCell(formulaText) =>
            val subAst = parser.parse(formulaText)
            evaluate(subAst, table, visited + coord)
        }
    }
  }
}