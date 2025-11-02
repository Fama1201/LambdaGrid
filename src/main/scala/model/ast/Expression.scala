package model.ast


sealed trait Expression







case class NumberLiteral(value: Int) extends Expression