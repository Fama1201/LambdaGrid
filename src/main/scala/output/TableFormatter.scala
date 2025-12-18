package output

import model._

/**
 * The blueprint for turning a Table object into a text string.
 * It could be CSV, Markdown, or anything else.
 */
trait TableFormatter {
  // We need the table and a flag to know if we should print A, B, 1, 2...
  def format(table: Table, showHeaders: Boolean): String
}

/**
 * Formats the table as CSV (Comma Separated Values).
 * Simple and standard.
 */
class CsvFormatter(separator: Char) extends TableFormatter {

  def format(table: Table, showHeaders: Boolean): String = {
    if (table.cells.isEmpty) return ""

    // CAMBIO: Calculamos minCol y maxCol para imprimir solo el rango relevante
    val minCol = table.cells.keys.map(_.col).min
    val maxCol = table.cells.keys.map(_.col).max
    val sb = new StringBuilder()

    // COLUMN HEADERS (A, B, C...)
    if (showHeaders) {
      sb.append("") // Espacio para la esquina de los números de fila
      for (col <- minCol to maxCol) { // CAMBIO: Iteramos desde minCol
        sb.append(separator)
        sb.append(getColumnName(col))
      }
      sb.append("\n")
    }

    // ROWS logic:
    // Only iterate over rows that actually exist.
    val rows = table.cells.keys.map(_.row).toSeq.distinct.sorted

    for (row <- rows) {
      // ROW HEADER (1, 2, 3...)
      if (showHeaders) {
        sb.append(row + 1)
        sb.append(separator)
      }

      // CAMBIO: Iteramos desde minCol hasta maxCol
      val rowStrings = (minCol to maxCol).map { col =>
        val cell = table.getCell(Coordinate(row, col))
        cellToString(cell)
      }
      sb.append(rowStrings.mkString(separator.toString))
      sb.append("\n")
    }

    sb.toString()
  }

  private def cellToString(cell: Cell): String = cell match {
    case NumberCell(v) => v.toString
    case FormulaCell(f) => f
    case EmptyCell => ""
  }

  // Helper to turn 0 -> A, 26 -> AA
  private def getColumnName(index: Int): String = {
    if (index < 26) ('A' + index).toChar.toString
    else {
      val first = ('A' + (index / 26) - 1).toChar
      val second = ('A' + (index % 26)).toChar
      s"$first$second"
    }
  }
}

/**
 * Formats the table as Markdown.
 * Useful for pretty printing in terminals or documentation.
 */
class MarkdownFormatter extends TableFormatter {

  def format(table: Table, showHeaders: Boolean): String = {
    if (table.cells.isEmpty) return ""

    // CAMBIO: Calculamos minCol y maxCol
    val minCol = table.cells.keys.map(_.col).min
    val maxCol = table.cells.keys.map(_.col).max
    val sb = new StringBuilder()

    // COLUMN HEADERS
    if (showHeaders) {
      sb.append("|   ") // Empty corner
      for (col <- minCol to maxCol) { // CAMBIO: Desde minCol
        sb.append(s"| ${getColumnName(col)} ")
      }
      sb.append("|\n")

      // Separator line
      sb.append("|---|")
      for (_ <- minCol to maxCol) sb.append("---|") // CAMBIO: Desde minCol
      sb.append("\n")
    }

    // ROWS: Only iterate existing rows, sorted.
    val rows = table.cells.keys.map(_.row).toSeq.distinct.sorted

    for (row <- rows) {
      // ROW HEADER
      if (showHeaders) {
        sb.append(s"| ${row + 1} | ")
      } else {
        sb.append("| ")
      }

      // CAMBIO: Desde minCol
      val rowStrings = (minCol to maxCol).map { col =>
        val cell = table.getCell(Coordinate(row, col))
        cellToString(cell)
      }

      if (!showHeaders) {
        sb.append(rowStrings.mkString(" | ") + " |\n")

        // Markdown Trick: Separator line after first row if headers are hidden
        if (rows.nonEmpty && row == rows.head) {
          val separatorLine = (minCol to maxCol).map(_ => "---").mkString(" | ")
          sb.append("| " + separatorLine + " |\n")
        }
      } else {
        sb.append(rowStrings.mkString(" | ") + " |\n")
      }
    }

    sb.toString()
  }

  private def cellToString(cell: Cell): String = cell match {
    case NumberCell(v) => v.toString
    case FormulaCell(f) => f
    case EmptyCell => " " // Markdown prefers a space
  }

  private def getColumnName(index: Int): String = {
    if (index < 26) ('A' + index).toChar.toString
    else {
      val first = ('A' + (index / 26) - 1).toChar
      val second = ('A' + (index % 26)).toChar
      s"$first$second"
    }
  }
}