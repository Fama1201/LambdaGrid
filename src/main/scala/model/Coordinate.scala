package model

// A simple wrapper for row and column indices.
// We use (row, col) internally (0-based), even though users see "A1".
case class Coordinate(row: Int, col: Int)

object Coordinate {

  /**
   * Converts a string like "A1" or "Z20" into a Coordinate(row, col).
   * This is the bridge between user input and our internal logic.
   */
  def fromString(s: String): Coordinate = {
    // 1. Split the string into letters (column) and numbers (row).
    // "AA12" becomes ("AA", "12")
    val (colStr, rowStr) = s.span(_.isLetter)

    // SECURITY CHECK: Validate input format strictly
    if (colStr.isEmpty || rowStr.isEmpty || !rowStr.forall(_.isDigit)) {
      throw new IllegalArgumentException(s"Invalid coordinate format: '$s'. Expected format like 'A1', 'Z20'.")
    }

    // 2. Convert Row:
    // User input is 1-based ("1" is the first row), so we subtract 1.
    val row = rowStr.toInt - 1

    // 3. Convert Column (The tricky part):
    // We treat letters as base-26 numbers (A=1, B=2... Z=26, AA=27).
    val col = colStr.toUpperCase.foldLeft(0) { (acc, char) =>
      // For each character, shift previous value by 26 and add the new letter's value.
      (acc * 26) + (char - 'A') + 1
    } - 1 // Finally subtract 1 to make it 0-based for our array logic.

    Coordinate(row, col)
  }
}