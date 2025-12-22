package parser

import model.ast._
import model.Coordinate
import scala.util.{Try, Success, Failure}

class FormulaParser(operators: Seq[Operator] = Seq(Add, Sub, Mul, Div)) {

  private val opByChar: Map[Char, Operator] = operators.map(op => op.symbol.head -> op).toMap

  def parse(formulaText: String): Expression = {
    val content = formulaText.stripPrefix("=")

   
    val splitPoint = content.zipWithIndex.foldLeft(Option.empty[(Int, Operator)]) {
      case (currentBest, (char, index)) =>
        opByChar.get(char) match {
          case Some(op) =>
            val isBetter = currentBest match {
              case None => true
              case Some((_, bestOp)) => op.precedence <= bestOp.precedence
            }
            if (isBetter) Some((index, op)) else currentBest

          case None => currentBest
        }
    }

    splitPoint match {
      case Some((idx, op)) =>
        val leftStr = content.substring(0, idx)
        val rightStr = content.substring(idx + 1)
        val leftExp = parseExpression(leftStr.trim)
        val rightExp = parseExpression(rightStr.trim)
        BinaryOperation(op, leftExp, rightExp)

      case None =>
        parseSimpleExpression(content.trim)
    }
  }

  private def parseExpression(text: String): Expression = {
    if (text.isEmpty) throw new IllegalArgumentException("Empty expression")
    parse(text)
  }

  private def parseSimpleExpression(text: String): Expression = {
    Try(text.toInt) match {
      case Success(number) => NumberLiteral(number)
      case Failure(_) =>
        Try(Coordinate.fromString(text)) match {
          case Success(coord) => CellReference(coord)
          case Failure(_) => throw new IllegalArgumentException(s"Invalid expression: '$text'")
        }
    }
  }
}