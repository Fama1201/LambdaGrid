package loader

import model._
import scala.io.Source
import scala.util.{Try, Success, Failure}

/**
 * The workhorse for reading files.
 * It reads text files and figures out where the columns are based on the separator.
 */
class CsvLoader(separator: Char) extends TableLoader {

  /**
   * Tries to read the file from disk.
   * We use a safe approach (Try/Success/Failure) so the app doesn't crash if the file is missing.
   */
  def load(path: String): Table = {

    // Try to open the file and read all lines at once
    val content = Try(Source.fromFile(path).getLines().toSeq)

    content match {
      case Success(lines) =>
        // Got the text! Now let's turn it into a Table.
        parse(lines)
      case Failure(exception) =>
        // Oops, file issue (not found, permission denied, etc).
        // Just warn the user and return an empty table.
        println(s"Error reading the file: ${exception.getMessage}")
        Table.empty
    }
  }

  /**
   * Converts raw strings into our Table model.
   * It maps (Row, Col) -> Cell.
   */
  def parse(lines: Seq[String]): Table = {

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
      // Try to make it a number.
      Try(text.toInt) match {
        case Success(number) => NumberCell(number)
        // If it's not a formula and not a number, we treat it as empty.
        // (This also handles text strings which we ignore for now)
        case Failure(_) => EmptyCell
      }
    }
  }
}