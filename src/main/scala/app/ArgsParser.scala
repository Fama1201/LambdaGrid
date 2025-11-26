package app

import model.Coordinate
import filter._
import scala.annotation.tailrec

// This parser handles all command line arguments.
// It uses a recursive approach to eat up the args list one by one.
object ArgsParser {

  // List of all available options for the help message.
  // We keep it here so we don't have to update a giant string manually.
  private val optionsInfo = Seq(
    ("--input-file <path>", "Path to the input CSV file (Required)"),
    ("--input-separator <char>", "Input column separator (default: ,)"),
    ("--output-file <path>", "Path to the output file (default: stdout)"),
    ("--output-format <csv|md>", "Output format (default: csv)"),
    ("--output-separator <char>", "Output column separator for CSV"),
    ("--stdout", "Print to console"),
    ("--headers", "Show row numbers and column letters"),
    ("--filter <col> <op> <val>", "Filter rows (e.g., A > 10)"),
    ("--filter-is-empty <col>", "Keep row if column is empty"),
    ("--filter-is-not-empty <col>", "Keep row if column is not empty"),
    ("--range <from> <to>", "Output only a specific range (e.g., A1 C3)"),
    ("--help, -h", "Show this help message")
  )

  // Main entry point to parse args array into our Config object
  def parse(args: Array[String]): AppConfig = {
    parseRec(args.toList, AppConfig())
  }

  // Prints the help message using the definitions above.
  // Aligns text nicely so it looks professional in the terminal.
  def printHelp(): Unit = {
    println("Usage: run --input-file <file> [options]")
    println("Options:")
    optionsInfo.foreach { case (flag, desc) =>
      println(f"  $flag%-30s $desc")
    }
  }

  // The recursive engine. It takes the list of remaining args and the current config.
  @tailrec
  private def parseRec(args: List[String], config: AppConfig): AppConfig = {
    args match {
      // Base case: No more args to process
      case Nil =>
        // Safety check: Did the user forget the most important thing?
        if (!config.showHelp && config.inputFile.isEmpty) {
          throw new IllegalArgumentException("Missing required argument: --input-file")
        }
        config

      // --- HELP ---
      // If user asks for help, we flag it. We don't exit here, just mark it.
      case "--help" :: _ | "-h" :: _ =>
        config.copy(showHelp = true)

      // --- INPUT OPTIONS ---
      case "--input-file" :: value :: tail =>
        parseRec(tail, config.copy(inputFile = value))

      case "--input-separator" :: value :: tail =>
        // Take just the first char. If they pass ";;", we take ';'.
        parseRec(tail, config.copy(inputSeparator = value.head))

      // --- OUTPUT OPTIONS ---
      case "--output-file" :: value :: tail =>
        parseRec(tail, config.copy(outputFile = Some(value)))

      case "--output-format" :: value :: tail =>
        parseRec(tail, config.copy(outputFormat = value))

      case "--output-separator" :: value :: tail =>
        parseRec(tail, config.copy(outputSeparator = value.head))

      // Explicitly set output to console (overrides file if set before)
      case "--stdout" :: tail =>
        parseRec(tail, config.copy(outputFile = None))

      case "--headers" :: tail =>
        parseRec(tail, config.copy(showHeaders = true))

      // --- FILTERS ---
      // This one consumes 3 arguments: col, op, val. A bit greedy.
      case "--filter" :: colStr :: op :: valStr :: tail =>
        val colIndex = parseColumnIndex(colStr)
        val filter = ValueFilter(colIndex, op, valStr.toInt)
        // Add new filter to the existing list (preserving order)
        parseRec(tail, config.copy(filters = config.filters :+ filter))

      case "--filter-is-empty" :: colStr :: tail =>
        val colIndex = parseColumnIndex(colStr)
        parseRec(tail, config.copy(filters = config.filters :+ EmptyFilter(colIndex)))

      case "--filter-is-not-empty" :: colStr :: tail =>
        val colIndex = parseColumnIndex(colStr)
        parseRec(tail, config.copy(filters = config.filters :+ NonEmptyFilter(colIndex)))

      // --- RANGE ---
      // Consumes 2 arguments: from and to
      case "--range" :: fromStr :: toStr :: tail =>
        val from = Coordinate.fromString(fromStr)
        val to = Coordinate.fromString(toStr)
        parseRec(tail, config.copy(range = Some((from, to))))

      // --- ERROR HANDLING ---
      // If we hit something we don't recognize, we complain immediately.
      case unknown :: _ =>
        throw new IllegalArgumentException(s"Unknown argument: $unknown")
    }
  }

  // Helper to convert "A" or "B" to 0 or 1.
  // We reuse Coordinate logic by faking a row "1".
  private def parseColumnIndex(colStr: String): Int = {
    Coordinate.fromString(colStr + "1").col
  }
}