package model.ast

import model.Coordinate

sealed trait Expression

case class NumberLiteral(value: Int) extends Expression
case class CellReference(coord: Coordinate) extends Expression

sealed trait Operator {
  def symbol: String
  def precedence: Int
  def apply(a: Int, b: Int): Int
}

case object Add extends Operator {
  val symbol = "+"; val precedence = 1
  def apply(a: Int, b: Int): Int = a + b
}
case object Sub extends Operator {
  val symbol = "-"; val precedence = 1
  def apply(a: Int, b: Int): Int = a - b
}
case object Mul extends Operator {
  val symbol = "*"; val precedence = 2
  def apply(a: Int, b: Int): Int = a * b
}
case object Div extends Operator {
  val symbol = "/"; val precedence = 2
  def apply(a: Int, b: Int): Int = if (b == 0) throw new ArithmeticException("Division by zero") else a / b
}

/**
 * Binary operation node with an explicit Operator ADT for extensibility.
 */
case class BinaryOperation(op: Operator, left: Expression, right: Expression) extends Expression