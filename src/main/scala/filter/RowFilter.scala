package filter

import model.{Table, Coordinate, NumberCell, EmptyCell}

sealed trait Comparator {
  def apply(a: Int, b: Int): Boolean
}
case object Lt extends Comparator { def apply(a: Int, b: Int) = a < b }
case object Gt extends Comparator { def apply(a: Int, b: Int) = a > b }
case object Le extends Comparator { def apply(a: Int, b: Int) = a <= b }
case object Ge extends Comparator { def apply(a: Int, b: Int) = a >= b }
case object Eq extends Comparator { def apply(a: Int, b: Int) = a == b }
case object Ne extends Comparator { def apply(a: Int, b: Int) = a != b }

/**
 * Contract (Interface) for any row filter.
 * It defines the "strategy" to decide if a row stays or goes.
 */
trait RowFilter {
  def keep(table: Table, rowIndex: Int): Boolean
}

/**
 * Strategy 1: Numeric value comparison.
 * E.g.: "Column A > 10"
 */
case class ValueFilter(colIndex: Int, comparator: Comparator, value: Int) extends RowFilter {

  def keep(table: Table, rowIndex: Int): Boolean = {
    // 1. Get the cell at the specific coordinate
    val cell = table.getCell(Coordinate(rowIndex, colIndex))

    // 2. Functional style check (No 'return' keyword needed)
    // The match expression itself returns the result of the comparison.
    cell match {
      case NumberCell(v) => comparator(v, value)
      case _ => false // If it's not a number (Empty or Formula), it fails the math check automatically.
    }
  }
}

/**
 * Strategy 2: Empty Filter.
 * Keeps the row ONLY if the cell in that column IS empty.
 * E.g.: "Show me rows where the 'Name' field is missing"
 */
case class EmptyFilter(colIndex: Int) extends RowFilter {
  def keep(table: Table, rowIndex: Int): Boolean = {
    val cell = table.getCell(Coordinate(rowIndex, colIndex))
    cell == EmptyCell
  }
}

/**
 * Strategy 3: Non-Empty Filter.
 * Keeps the row ONLY if the cell in that column has content.
 * E.g.: "Delete all rows that don't have an ID"
 */
case class NonEmptyFilter(colIndex: Int) extends RowFilter {
  def keep(table: Table, rowIndex: Int): Boolean = {
    val cell = table.getCell(Coordinate(rowIndex, colIndex))
    cell != EmptyCell
  }
}