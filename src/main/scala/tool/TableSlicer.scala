package tool

import model.{Table, Coordinate}

class TableSlicer {

  /**
   * Cuts a specific rectangular area out of the table.
   * Useful when you only want to see a specific region (like A1 to B10).
   */
  def slice(table: Table, c1: Coordinate, c2: Coordinate): Table = {
    // 1. Calculate the real boundaries (Top-Left and Bottom-Right).
    // We use min and max so the user can be sloppy with the order (e.g., C3 to A1 works too).
    val minRow = math.min(c1.row, c2.row)
    val maxRow = math.max(c1.row, c2.row)
    val minCol = math.min(c1.col, c2.col)
    val maxCol = math.max(c1.col, c2.col)

    // 2. Filter the cells
    // We look at every cell in the original table...
    val newCells = table.cells.filter { case (coord, _) =>
      // ...and keep it ONLY if it falls inside our calculated box.
      coord.row >= minRow && coord.row <= maxRow &&
        coord.col >= minCol && coord.col <= maxCol
    }

    // 3. Return the sliced result as a new Table
    Table(newCells)
  }
}