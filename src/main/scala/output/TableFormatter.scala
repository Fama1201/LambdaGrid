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

    // 1. Figure out how wide the table is (max column index)
    val maxCol = table.cells.keys.map(_.col).max
    val sb = new StringBuilder()

    // COLUMN HEADERS (A, B, C...)
    if (showHeaders) {
      sb.append("") // Empty corner space
      for (col <- 0 to maxCol) {
        sb.append(separator)
        sb.append(getColumnName(col))
      }
      sb.append("\n")
    }

    // ROWS logic:
    // We get all unique row indices and sort them to print in order.
    // This fixes the "ghost row" issue by only iterating over rows that actually exist.
    val rows = table.cells.keys.map(_.row).toSeq.distinct.sorted

    for (row <- rows) {
      // ROW HEADER (1, 2, 3...)
      if (showHeaders) {
        sb.append(row + 1)
        sb.append(separator)
      }

      val rowStrings = (0 to maxCol).map { col =>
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

    val maxCol = table.cells.keys.map(_.col).max
    val sb = new StringBuilder()

    // COLUMN HEADERS
    if (showHeaders) {
      sb.append("|   ") // Empty corner
      for (col <- 0 to maxCol) {
        sb.append(s"| ${getColumnName(col)} ")
      }
      sb.append("|\n")

      // The separator line is mandatory in Markdown tables
      sb.append("|---|")
      for (_ <- 0 to maxCol) sb.append("---|")
      sb.append("\n")
    }

    // ROWS: Only iterate existing rows, sorted.
    val rows = table.cells.keys.map(_.row).toSeq.distinct.sorted

    for (row <- rows) {
      // ROW HEADER
      if (showHeaders) {
        // Fix: Added missing vertical bar for proper formatting "| 1 |"
        sb.append(s"| ${row + 1} | ")
      } else {
        sb.append("| ")
      }

      val rowStrings = (0 to maxCol).map { col =>
        val cell = table.getCell(Coordinate(row, col))
        cellToString(cell)
      }

      if (!showHeaders) {
        sb.append(rowStrings.mkString(" | ") + " |\n")

        // Markdown Trick: If headers are OFF, we still need a separator line
        // after the first visual row to make it a valid table.
        if (rows.nonEmpty && row == rows.head) {
          val separatorLine = (0 to maxCol).map(_ => "---").mkString(" | ")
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
    case EmptyCell => " " // Markdown prefers a space over empty string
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