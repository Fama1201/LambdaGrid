package app

import model.Coordinate
import filter._
import scala.annotation.tailrec

// Extensible CLI based on small handlers (Chain of Responsibility).
trait CliArgHandler {
  def command: String
  def description: String
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)]
}

private class InputFileHandler extends CliArgHandler {
  val command = "--input-file"
  val description = "Path to the input CSV file (Required)"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: value :: tail => Some((tail, config.copy(inputFile = value)))
    case _ => None
  }
}
private class InputSeparatorHandler extends CliArgHandler {
  val command = "--input-separator"
  val description = "Input column separator (default: ,)"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: value :: tail => Some((tail, config.copy(inputSeparator = value.head)))
    case _ => None
  }
}
private class OutputFileHandler extends CliArgHandler {
  val command = "--output-file"
  val description = "Path to the output file (default: stdout)"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: value :: tail => Some((tail, config.copy(outputFile = Some(value))))
    case _ => None
  }
}
private class OutputFormatHandler extends CliArgHandler {
  val command = "--output-format"
  val description = "Output format <csv|md> (default: csv)"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: value :: tail => Some((tail, config.copy(outputFormat = value)))
    case _ => None
  }
}
private class OutputSeparatorHandler extends CliArgHandler {
  val command = "--output-separator"
  val description = "Output column separator for CSV"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: value :: tail => Some((tail, config.copy(outputSeparator = value.head)))
    case _ => None
  }
}
private class StdoutHandler extends CliArgHandler {
  val command = "--stdout"
  val description = "Print to console"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: tail => Some((tail, config.copy(outputFile = None)))
    case _ => None
  }
}
private class HeadersHandler extends CliArgHandler {
  val command = "--headers"
  val description = "Show row numbers and column letters"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: tail => Some((tail, config.copy(showHeaders = true)))
    case _ => None
  }
}
private class RangeHandler extends CliArgHandler {
  val command = "--range"
  val description = "Output only a specific range (e.g., --range A1 C3)"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: fromStr :: toStr :: tail =>
      val from = Coordinate.fromString(fromStr)
      val to = Coordinate.fromString(toStr)
      Some((tail, config.copy(range = Some((from, to)))))
    case _ => None
  }
}

// String -> Comparator mapping isolated for extensibility
object ComparatorRegistry {
  private val map: Map[String, Comparator] = Map(
    ">" -> Gt,
    "<" -> Lt,
    ">=" -> Ge,
    "<=" -> Le,
    "==" -> Eq,
    "!=" -> Ne
  )
  def fromString(s: String): Comparator = map.getOrElse(s, throw new IllegalArgumentException(s"Unknown comparator: $s"))
}

private class FilterHandler extends CliArgHandler {
  val command = "--filter"
  val description = "Filter rows (e.g., --filter A > 10)"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: colStr :: op :: valStr :: tail =>
      val colIndex = Coordinate.fromString(colStr + "1").col
      val comp = ComparatorRegistry.fromString(op)
      val filter = ValueFilter(colIndex, comp, valStr.toInt)
      Some((tail, config.copy(filters = config.filters :+ filter)))
    case _ => None
  }
}
private class FilterIsEmptyHandler extends CliArgHandler {
  val command = "--filter-is-empty"
  val description = "Keep row if column is empty"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: colStr :: tail =>
      val colIndex = Coordinate.fromString(colStr + "1").col
      Some((tail, config.copy(filters = config.filters :+ EmptyFilter(colIndex))))
    case _ => None
  }
}
private class FilterIsNotEmptyHandler extends CliArgHandler {
  val command = "--filter-is-not-empty"
  val description = "Keep row if column is not empty"
  def handle(args: List[String], config: AppConfig) = args match {
    case `command` :: colStr :: tail =>
      val colIndex = Coordinate.fromString(colStr + "1").col
      Some((tail, config.copy(filters = config.filters :+ NonEmptyFilter(colIndex))))
    case _ => None
  }
}

object ArgsParser {
  private val handlers: List[CliArgHandler] = List(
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

  def printHelp(): Unit = {
    println("Usage: run --input-file <file> [options]")
    println("Options:")
    handlers.foreach(h => println(f"  ${h.command}%-30s ${h.description}"))
    println(f"  --help, -h                   Show this help message")
  }

  @tailrec
  private def parseRec(args: List[String], config: AppConfig): AppConfig = args match {
    case Nil =>
      if (!config.showHelp && config.inputFile.isEmpty)
        throw new IllegalArgumentException("Missing required argument: --input-file")
      config
    case "--help" :: _ | "-h" :: _ => config.copy(showHelp = true)
    case head :: _ =>
      handlers.view.flatMap(_.handle(args, config)).headOption match {
        case Some((rest, newCfg)) => parseRec(rest, newCfg)
        case None => throw new IllegalArgumentException(s"Unknown argument: $head")
      }
  }
}