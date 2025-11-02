package model





sealed trait Cell

case class NumberCell(value : Int) extends Cell



case class FormulaCell(conten : String) extends Cell


case object EmptyCell extends Cell