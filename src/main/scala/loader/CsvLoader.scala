package loader

import model._


class CsvLoader(separator: Char) extends TableFormat {


  override def parse(lines: Seq[String]): Table = {

    // Double loop magic:
    // 1. Iterate over rows (lines)
    // 2. Iterate over columns (split by separator)
    val cellsMap = lines.zipWithIndex.flatMap { case (line, rowIndex) =>

      line.split(separator).zipWithIndex.map { case (cellText, colIndex) =>

        val coord = Coordinate(rowIndex, colIndex)
        // Figure out if it's a number, formula, or empty
        val cell = parseCell(cellText.trim)

        // Return the pair for the Map
        (coord, cell)
      }
    }.toMap

    Table(cellsMap)
  }

  /**
   * Decides what type of cell we have based on the text.
   */
  private def parseCell(text: String): Cell = {

    // If it starts with '=', it's definitely a formula.
    if (text.startsWith("=")) {
      FormulaCell(text)
    } else {
      // Try to make it a number, otherwise treat as empty for our purposes
      scala.util.Try(text.toInt).toOption.map(NumberCell.apply).getOrElse(EmptyCell)
    }
  }
}