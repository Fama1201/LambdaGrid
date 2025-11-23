package evaluator

import model.ast._
import model.{Table, Coordinate}
import parser.FormulaParser // Necesitamos importar el Parser

/**
 * Ahora el Evaluador necesita un PARSER.
 * ¿Por qué? Porque si encuentra una celda con fórmula (texto),
 * necesita convertirla a AST para poder seguir evaluando.
 */
class FormulaEvaluator(parser: FormulaParser) {

  /**
   * Calcula el valor de una expresión.
   * * @param expr El AST a evaluar.
   * @param table La tabla de datos.
   * @param visited (NUEVO) El conjunto de celdas que ya hemos visitado en esta cadena.
   * Por defecto es un Set vacío.
   */
  def evaluate(expr: Expression, table: Table, visited: Set[Coordinate] = Set.empty): Int = {
    expr match {
      case NumberLiteral(value) => value

      case BinaryOperation(op, left, right) =>
        // Pasamos el set 'visited' a las llamadas recursivas
        val leftValue = evaluate(left, table, visited)
        val rightValue = evaluate(right, table, visited)

        op match {
          case "+" => leftValue + rightValue
          case "-" => leftValue - rightValue
          case "*" => leftValue * rightValue
          case "/" =>
            if (rightValue == 0) throw new ArithmeticException("Division by zero")
            else leftValue / rightValue
          case _ => throw new IllegalArgumentException(s"Unknown operator: $op")
        }

      case CellReference(coord) =>
        // 1. DETECCIÓN DE CICLOS 🛑
        // Si la coordenada ya está en nuestro saco de migajas, ¡hemos vuelto al inicio!
        if (visited.contains(coord)) {
          throw new RuntimeException(s"Cyclic dependency detected at ${coord}")
        }

        // 2. BUSCAR EN LA TABLA
        val cell = table.getCell(coord)

        // 3. DECIDIR QUÉ HACER
        cell match {
          case model.NumberCell(v) => v

          case model.EmptyCell => 0

          case model.FormulaCell(formulaText) =>
            // ¡AQUÍ ESTÁ LA MAGIA! ✨
            // A. Parseamos el texto de la celda referenciada ("=B1") -> AST
            val subAst = parser.parse(formulaText)

            // B. Evaluamos ese nuevo AST recursivamente.
            // IMPORTANTE: Añadimos la coordenada actual al set 'visited' (+ coord)
            // para que los hijos sepan que ya pasamos por aquí.
            evaluate(subAst, table, visited + coord)
        }
    }
  }
}