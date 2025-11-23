package parser

import model.ast._
import model.Coordinate
import scala.util.{Try, Success, Failure}

class FormulaParser {

  def parse(formulaText: String): Expression = {
    val content = formulaText.drop(1) // Quita el "="

    // 1. Intentamos buscar operadores (+, -, *, /)
    // Buscamos el PRIMER operador que aparezca
    val operators = Set('+', '-', '*', '/')

    // .find nos devuelve un Option[Char] (Some('+') o None)
    val foundOp = content.find(char => operators.contains(char))

    foundOp match {
      case Some(op) =>
        // ¡ENCONTRAMOS UN OPERADOR! (Es una operación binaria)
        // Dividimos el string en dos partes usando el operador
        val Array(leftStr, rightStr) = content.split(s"\\$op", 2)
        // Nota: ponemos "\\" antes del op porque split usa Regex y '+' es especial.

        // RECURSIVIDAD 🔄
        // Llamamos a parseExpression (que crearemos abajo) para cada lado.
        // No llamamos a 'parse' porque 'parse' espera que empiece con '='.
        val leftExp = parseExpression(leftStr.trim)
        val rightExp = parseExpression(rightStr.trim)

        BinaryOperation(op.toString, leftExp, rightExp)

      case None =>
        // NO HAY OPERADOR. Debe ser un número o una referencia simple.
        parseSimpleExpression(content)
    }
  }

  // Helper para partes que NO empiezan con '=' (como "5" o "A1")
  private def parseExpression(text: String): Expression = {
    // Por ahora asumimos que las sub-expresiones son simples.
    // (Más adelante aquí manejaremos recursividad completa).
    parseSimpleExpression(text)
  }

  // Helper para lo básico (Número o Celda)
  private def parseSimpleExpression(text: String): Expression = {
    Try(text.toInt) match {
      case Success(number) => NumberLiteral(number)
      case Failure(_) =>
        Try(Coordinate.fromString(text)) match {
          case Success(coord) => CellReference(coord)
          case Failure(_) => throw new IllegalArgumentException(s"Invalid expression: $text")
        }
    }
  }
}