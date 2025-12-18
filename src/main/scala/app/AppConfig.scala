package app

import filter.RowFilter
import model.Coordinate

// Holds all the settings parsed from the command line arguments.
// It's a case class, so it's immutable and easy to copy when updating flags.
case class AppConfig(
                      // The path to the input CSV file. This is the only mandatory argument.
                      inputFile: String = "",

                      // The character used to split columns in the input file (default is comma).
                      inputSeparator: Char = ',',

                      // A list of filters (like "A > 10") to apply to the table rows.
                      filters: Seq[RowFilter] = Seq.empty,

                      // Optional range to cut the table (e.g., from A1 to C3). None means keep everything.
                      range: Option[(Coordinate, Coordinate)] = None,

                      // Where to save the result. If None, it prints to the console (stdout).
                      outputFile: Option[String] = None,

                      // The format for the output: "csv" or "md" (Markdown).
                      outputFormat: String = "csv",

                      // The character used to split columns in the output CSV.
                      outputSeparator: Char = ',',

                      // If true, adds row numbers (1, 2...) and column letters (A, B...) to the output.
                      showHeaders: Boolean = false,

                      // If true, the program just prints the help message and exits.
                      showHelp: Boolean = false
                    )