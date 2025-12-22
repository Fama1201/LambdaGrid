package filter

import model.{Table, Coordinate}

class TableFilterer {

  /**
   * Applies a list of filters to the table.
   * Returns a NEW table instance (immutability rule).
   */
  def apply(table: Table, filters: Seq[RowFilter]): Table = {
    // Optimization: If there are no filters, don't waste time.
    if (filters.isEmpty) {
      table
    } else {
      // 1. Get all unique row numbers currently in the table
      // We map keys to rows and use toSet to remove duplicates.
      val rowIndices = table.cells.keys.map(_.row).toSet

      // 2. Identify "Survivor Rows"
      // We keep a row only if it satisfies ALL filters (AND logic).
      val validRows = rowIndices.filter { rowIndex =>
        // 'forall' returns true only if the row passes every single filter in the list.
        filters.forall(filter => filter.keep(table, rowIndex))
      }

      // 3. Build the new cell map
      // We filter the original map, keeping only cells belonging to valid rows.
      val newCells = table.cells.filter { case (coord, _) =>
        validRows.contains(coord.row)
      }

      // 4. Return the new filtered table
      Table(newCells)
    }
  }
}