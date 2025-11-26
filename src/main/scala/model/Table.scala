package model

/**
 * Represents the entire spreadsheet.
 * Key Concept: Immutability. We never modify this object directly.
 * Instead, operations like 'putCell' return a brand NEW Table with the changes.
 *
 * @param cells A map storing only the non-empty cells to save memory.
 */
case class Table(cells: Map[Coordinate, Cell]) {

  /**
   * Safely retrieves a cell at a specific coordinate.
   * If the coordinate isn't in our map, we assume it's an EmptyCell.
   * This prevents "NullPointerExceptions".
   */
  def getCell(coord: Coordinate): Cell = {
    cells.getOrElse(coord, EmptyCell)
  }

  /**
   * Adds or updates a cell at a given coordinate.
   * Since this class is immutable, we create a new Map and return a new Table wrapper.
   * The old table remains unchanged (safe for history/undo features).
   */
  def putCell(coord: Coordinate, cell: Cell): Table = {
    // .updated() on an immutable Map creates a new Map efficiently
    val newCells = cells.updated(coord, cell)
    // Return a new instance of Table with the updated data
    this.copy(cells = newCells)
  }
}

/**
 * Companion Object for easy creation.
 */
object Table {
  /**
   * Factory method to create a fresh, empty table.
   * Usage: val t = Table.empty
   */
  def empty: Table = Table(Map.empty[Coordinate, Cell])
}