package loader

import model._
import scala.io.Source
import scala.util.{Try, Success, Failure}

/**
 * Implements the TableLoader trait.
 * This class is responsible for parsing text from a CSV file.
 *
 * @param separator The character used to separate columns (e.g., ',' or ';')
 */
class CsvLoader(separator: Char) extends TableLoader {

  /**
   * Loads and parses a CSV file from the specified path.
   *
   * @param path The file system path to the CSV file.
   * @return A Table object representing the parsed data.
   * Returns Table.empty if file reading fails.
   */
  def load(path: String): Table = {

    // Use Try to handle potential IOExceptions (e.g., file not found)
    val content = Try(Source.fromFile(path).getLines().toSeq)

    content match {
      case Success(lines) =>
        // File read successfully, proceed to parse the lines
        parse(lines)
      case Failure(exception) =>
        // Log the error and return an empty table as a safe default
        println(s"Error reading the file: ${exception.getMessage}")
        Table.empty
    }
  }

  /**
   * Parses a sequence of raw string lines into a Table.
   * This is the core parsing logic.
   *
   * @param lines The sequence of strings read from the file.
   * @return A Table object.
   */
  def parse(lines: Seq[String]): Table = {

    // We need to create a Map[Coordinate, Cell] to build the Table.
    // We iterate over lines with their index (rowIndex).
    val cellsMap = lines.zipWithIndex.flatMap { case (line, rowIndex) =>

      // For each line, split it by the separator and get the cell's text and index (colIndex).
      line.split(separator).zipWithIndex.map { case (cellText, colIndex) =>

        // Create the coordinate for this cell
        val coord = Coordinate(rowIndex, colIndex)
        // Parse the raw text into a specific Cell type (Number, Formula, etc.)
        val cell = parseCell(cellText.trim)

        // Return a tuple (Key, Value) for the map
        (coord, cell)
      }
    }.toMap // Collect all tuples into the final Map

    Table(cellsMap)
  }

  /**
   * Parses a single string value into its corresponding Cell type.
   *
   * @param text The raw string content of a single cell.
   * @return A Cell subclass (FormulaCell, NumberCell, or EmptyCell).
   */
  private def parseCell(text: String): Cell = {

    // Rule 1: If it starts with '=', it's a formula.
    if (text.startsWith("=")) {
      FormulaCell(text)
    } else {
      // Rule 2: If not a formula, try to parse it as an integer.
      Try(text.toInt) match {
        case Success(number) => NumberCell(number)
        // Rule 3: If it's not an int, default to EmptyCell.
        case Failure(_) => EmptyCell
      }
    }
  }
}