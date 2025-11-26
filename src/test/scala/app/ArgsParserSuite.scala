package app

import model.Coordinate
import filter._
import scala.annotation.tailrec

// Definimos el contrato para cada manejador de argumentos
trait ArgHandler {
  def command: String
  def description: String
  // Intenta manejar el argumento actual.
  // Retorna Some((nuevosArgs, nuevaConfig)) si lo manejó, o None si no es su comando.
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)]
}

// Implementaciones independientes para cada parámetro (Lógica aislada)
class InputFileHandler extends ArgHandler {
  val command = "--input-file"
  val description = "Path to the input CSV file (Required)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: value :: tail => Some((tail, config.copy(inputFile = value)))
    case _ => None
  }
}

class InputSeparatorHandler extends ArgHandler {
  val command = "--input-separator"
  val description = "Input column separator (default: ,)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: value :: tail => Some((tail, config.copy(inputSeparator = value.head)))
    case _ => None
  }
}

class OutputFileHandler extends ArgHandler {
  val command = "--output-file"
  val description = "Path to the output file (default: stdout)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: value :: tail => Some((tail, config.copy(outputFile = Some(value))))
    case _ => None
  }
}

class OutputFormatHandler extends ArgHandler {
  val command = "--output-format"
  val description = "Output format <csv|md> (default: csv)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: value :: tail => Some((tail, config.copy(outputFormat = value)))
    case _ => None
  }
}

class OutputSeparatorHandler extends ArgHandler {
  val command = "--output-separator"
  val description = "Output column separator for CSV"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: value :: tail => Some((tail, config.copy(outputSeparator = value.head)))
    case _ => None
  }
}

class StdoutHandler extends ArgHandler {
  val command = "--stdout"
  val description = "Print to console"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: tail => Some((tail, config.copy(outputFile = None)))
    case _ => None
  }
}

class HeadersHandler extends ArgHandler {
  val command = "--headers"
  val description = "Show row numbers and column letters"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: tail => Some((tail, config.copy(showHeaders = true)))
    case _ => None
  }
}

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

// Filtros: Lógica un poco más compleja, encapsulada aquí
class FilterHandler extends ArgHandler {
  val command = "--filter"
  val description = "Filter rows (e.g., --filter A > 10)"
  def handle(args: List[String], config: AppConfig): Option[(List[String], AppConfig)] = args match {
    case `command` :: colStr :: op :: valStr :: tail =>
      val colIndex = Coordinate.fromString(colStr + "1").col
      val filter = ValueFilter(colIndex, op, valStr.toInt)
      Some((tail, config.copy(filters = config.filters :+ filter)))
    case _ => None
  }
}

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

// Parser Principal que coordina los Handlers
object ArgsParser {

  // Lista de todos los handlers disponibles. ¡Extender es tan fácil como agregar una línea aquí!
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

  // Construye la ayuda dinámicamente preguntando a cada handler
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
        // Validación final
        if (!config.showHelp && config.inputFile.isEmpty)
          throw new IllegalArgumentException("Missing required argument: --input-file")
        config

      case "--help" :: _ | "-h" :: _ =>
        config.copy(showHelp = true)

      case head :: _ =>
        // Buscamos un handler que acepte este argumento
        val processedOpt = handlers.view.flatMap(_.handle(args, config)).headOption

        processedOpt match {
          case Some((newArgs, newConfig)) => parseRec(newArgs, newConfig)
          case None => throw new IllegalArgumentException(s"Unknown argument: $head")
        }
    }
  }
}