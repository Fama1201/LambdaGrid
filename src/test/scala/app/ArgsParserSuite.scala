package app

import model.Coordinate
import filter._
import scala.annotation.tailrec

/**
 * Interface for any command-line argument handler.
 * This makes our CLI extensible. Want a new flag? Just add a new class here.
 */
trait ArgHandler {
  def command: String
  def description: String
  // Returns Some((remainingArgs, updatedConfig)) if it handled the argument.
  // Returns None if this handler doesn't care about the current argument.
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)]
}

// --- Individual Handlers (Separation of Concerns) ---

// Handles "--input-file"
class InputFileHandler extends ArgHandler {
  val command = "--input-file"
  val description = "Path to the input CSV file (Required)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: value :: tail => Some((tail, config.copy(inputFile = value)))
    case _ => None
  }
}

// Handles "--input-separator" (e.g., set semicolon instead of comma)
class InputSeparatorHandler extends ArgHandler {
  val command = "--input-separator"
  val description = "Input column separator (default: ,)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: value :: tail => Some((tail, config.copy(inputSeparator = value.head)))
    case _ => None
  }
}

// Handles "--output-file"
class OutputFileHandler extends ArgHandler {
  val command = "--output-file"
  val description = "Path to the output file (default: stdout)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: value :: tail => Some((tail, config.copy(outputFile = Some(value))))
    case _ => None
  }
}

// Handles "--output-format" (csv or md)
class OutputFormatHandler extends ArgHandler {
  val command = "--output-format"
  val description = "Output format <csv|md> (default: csv)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: value :: tail => Some((tail, config.copy(outputFormat = value)))
    case _ => None
  }
}

// Handles "--output-separator"
class OutputSeparatorHandler extends ArgHandler {
  val command = "--output-separator"
  val description = "Output column separator for CSV"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: value :: tail => Some((tail, config.copy(outputSeparator = value.head)))
    case _ => None
  }
}

// Handles "--stdout" flag (force console output)
class StdoutHandler extends ArgHandler {
  val command = "--stdout"
  val description = "Print to console"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: tail => Some((tail, config.copy(outputFile = None)))
    case _ => None
  }
}

// Handles "--headers" flag
class HeadersHandler extends ArgHandler {
  val command = "--headers"
  val description = "Show row numbers and column letters"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: tail => Some((tail, config.copy(showHeaders = true)))
    case _ => None
  }
}

// Handles "--range" (e.g. A1 C3)
class RangeHandler extends ArgHandler {
  val command = "--range"
  val description = "Output only a specific range (e.g., --range A1 C3)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: fromStr :: toStr :: tail =>
      val from = Coordinate.fromString(fromStr)
      val to = Coordinate.fromString(toStr)
      Some((tail, config.copy(range = Some((from, to)))))
    case _ => None
  }
}

// Handles standard value filters "--filter A > 10"
class FilterHandler extends ArgHandler {
  val command = "--filter"
  val description = "Filter rows (e.g., --filter A > 10)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: colStr :: op :: valStr :: tail =>
      // We parse "A" as a column index 0
      val colIndex = Coordinate.fromString(colStr + "1").col
      val filter = ValueFilter(colIndex, op, valStr.toInt)
      Some((tail, config.copy(filters = config.filters :+ filter)))
    case _ => None
  }
}

// Handles "--filter-is-empty"
class FilterIsEmptyHandler extends ArgHandler {
  val command = "--filter-is-empty"
  val description = "Keep row if column is empty"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: colStr :: tail =>
      val colIndex = Coordinate.fromString(colStr + "1").col
      Some((tail, config.copy(filters = config.filters :+ EmptyFilter(colIndex))))
    case _ => None
  }
}

// Handles "--filter-is-not-empty"
class FilterIsNotEmptyHandler extends ArgHandler {
  val command = "--filter-is-not-empty"
  val description = "Keep row if column is not empty"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: colStr :: tail =>
      val colIndex = Coordinate.fromString(colStr + "1").col
      Some((tail, config.copy(filters = config.filters :+ NonEmptyFilter(colIndex))))
    case _ => None
  }
}

/**
 * Main parser logic.
 * It iterates through the list of arguments and asks each Handler: "Is this yours?"
 */
object ArgsParser {

  // Registry of all available handlers. Easy to maintain.
  private val handlers: List[ArgHandler] = List(
    new InputFileHandler,
    new InputSeparatorHandler,
    new OutputFileHandler,
    new OutputFormatHandler,
    new OutputSeparatorHandler,
    new StdoutHandler,
    new HeadersHandler,
    new RangeHandler,
    new FilterHandler,
    new FilterIsEmptyHandler,
    new FilterIsNotEmptyHandler
  )

  def parse(args: Array[String]): AppConfig = parseRec(args.toList, AppConfig())

  // Automatically generates help text from the handlers' descriptions.
  def printHelp(): Unit = {
    println("Usage: run --input-file <file> [options]")
    println("Options:")
    handlers.foreach { handler =>
      println(f"  ${handler.command}%-30s ${handler.description}")
    }
    println(f"  --help, -h                   Show this help message")
  }

  @tailrec
  private def parseRec(args: List[String], config: AppConfig): AppConfig = {
    args match {
      case Nil =>
        // Validation: Did we get the mandatory input file?
        if (!config.showHelp && config.inputFile.isEmpty)
          throw new IllegalArgumentException("Missing required argument: --input-file")
        config

      case "--help" :: _ | "-h" :: _ =>
        config.copy(showHelp = true)

      case head :: _ =>
        // Try to find a handler that accepts the current argument
        val processedOpt = handlers.view.flatMap(_.handle(args, config)).headOption

        processedOpt match {
          case Some((newArgs, newConfig)) => parseRec(newArgs, newConfig)
          case None => throw new IllegalArgumentException(s"Unknown argument: $head")
        }
    }
  }
}