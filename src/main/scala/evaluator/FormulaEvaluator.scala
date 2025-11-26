package evaluator

import model.ast._
import model.{Table, Coordinate, Cell, NumberCell, FormulaCell, EmptyCell}
import parser.FormulaParser

// This class does the heavy lifting: calculating the math.
// We pass the operators map in the constructor so we can easily add new math tricks later.
class FormulaEvaluator(parser: FormulaParser, operators: Map[String, (Int, Int) => Int]) {

  // The main recursive engine.
  // 'visited' keeps track of cells we've seen to stop infinite loops (A1 -> B1 -> A1).
  def evaluate(expr: Expression, table: Table, visited: Set[Coordinate] = Set.empty): Cell = {
    expr match {
      // Base case: It's just a number, wrap it in a cell.
      case NumberLiteral(value) => NumberCell(value)

      case BinaryOperation(op, left, right) =>
        // Recursive step: Solve the left and right sides first.
        val leftCell = evaluate(left, table, visited)
        val rightCell = evaluate(right, table, visited)

        // Helper: Try to get a raw integer from the cell.
        // If it's empty or weird, we can't do math, so we complain.
        def extractValue(c: Cell): Int = c match {
          case NumberCell(v) => v
          case EmptyCell => throw new ArithmeticException("Invalid operation on empty cell")
          case FormulaCell(s) => throw new RuntimeException(s"Unexpected formula in evaluation: $s")
        }

        val leftValue = extractValue(leftCell)
        val rightValue = extractValue(rightCell)

        // Look up the operator function (like + or *) and execute it.
        operators.get(op) match {
          case Some(operationFunc) => NumberCell(operationFunc(leftValue, rightValue))
          case None => throw new IllegalArgumentException(s"Unknown operator: $op")
        }

      case CellReference(coord) =>
        // Cycle check: Have we been here before in this chain?
        if (visited.contains(coord)) throw new RuntimeException(s"Cyclic dependency detected at ${coord}")

        val cell = table.getCell(coord)
        cell match {
          case NumberCell(v) => NumberCell(v)
          case EmptyCell => EmptyCell
          case FormulaCell(formulaText) =>
            // If it's another formula, parse it on the fly and dive deeper.
            val subAst = parser.parse(formulaText)
            evaluate(subAst, table, visited + coord)
        }
    }
  }
}