package filter

import model.{Table, Coordinate, NumberCell, EmptyCell}

/**
 * Contract (Interface) for any row filter.
 * It defines the "strategy" to decide if a row stays or goes.
 */
trait RowFilter {
  /**
   * Decides if a row should be kept in the table.
   * @param table The full table
   * @param rowIndex The index of the row we are checking
   * @return true if the row stays, false if it gets deleted.
   */
  def keep(table: Table, rowIndex: Int): Boolean
}

/**
 * Strategy 1: Numeric value comparison.
 * E.g.: "Column A > 10"
 */
case class ValueFilter(colIndex: Int, operator: String, value: Int) extends RowFilter {

  def keep(table: Table, rowIndex: Int): Boolean = {
    // 1. Get the cell at the specific coordinate
    val cell = table.getCell(Coordinate(rowIndex, colIndex))

    // 2. Extract value only if it is a number
    val cellValue = cell match {
      case NumberCell(v) => v
      case _ => return false // If it's text or empty, it fails the math check
    }

    // 3. Compare based on the operator string
    operator match {
      case ">"  => cellValue > value
      case "<"  => cellValue < value
      case ">=" => cellValue >= value
      case "<=" => cellValue <= value
      case "==" => cellValue == value
      case "!=" => cellValue != value
      case _    => false // Unknown operator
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