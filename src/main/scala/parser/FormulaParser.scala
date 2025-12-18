package parser

import model.ast._
import model.Coordinate
import scala.util.{Try, Success, Failure}

/**
 * Turns raw formula strings (like "=A1+5") into an Abstract Syntax Tree (AST).
 *
 * Key Feature: Extensibility.
 * Instead of hardcoding operators inside methods, we accept valid operators in the constructor.
 * This makes adding new math symbols (like '%') trivial.
 */
class FormulaParser(validOperators: Set[Char] = Set('+', '-', '*', '/')) {

  /**
   * The main entry point.
   * It assumes the string starts with '='.
   */
  def parse(formulaText: String): Expression = {
    // 1. Drop the '=' sign.
    val content = formulaText.drop(1)

    // 2. Dynamic Operator Lookup
    // We search for the first character that matches our 'validOperators' set.
    // This means we don't have a hardcoded switch/match here.
    val foundOp = content.find(char => validOperators.contains(char))

    foundOp match {
      case Some(op) =>
        // Found one! Split the string into Left and Right operands.
        // We use "\\" to escape the char because split() expects a Regex.
        val Array(leftStr, rightStr) = content.split(s"\\$op", 2)

        // Recursively parse both sides
        val leftExp = parseExpression(leftStr.trim)
        val rightExp = parseExpression(rightStr.trim)

        // Return the tree node
        BinaryOperation(op.toString, leftExp, rightExp)

      case None =>
        // No operator found? It must be a simple value (Number or Reference).
        parseSimpleExpression(content)
    }
  }

  // Helper method to keep things organized
  private def parseExpression(text: String): Expression = parseSimpleExpression(text)

  /**
   * Tries to figure out if a string is a Number or a Cell Reference.
   */
  private def parseSimpleExpression(text: String): Expression = {
    // Plan A: Is it a pure integer? (e.g., "42")
    Try(text.toInt) match {
      case Success(number) => NumberLiteral(number)

      // Plan B: If not an int, is it a coordinate? (e.g., "A1")
      case Failure(_) => Try(Coordinate.fromString(text)) match {
        case Success(coord) => CellReference(coord)
        // Plan C: It's garbage. Throw error.
        case Failure(_) => throw new IllegalArgumentException(s"Invalid expression: $text")
      }
    }
  }
}