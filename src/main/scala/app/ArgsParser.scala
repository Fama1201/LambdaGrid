package app

import model.Coordinate
import filter._
import scala.annotation.tailrec

object ArgsParser {

  // Definimos la lista de opciones para generar el texto de ayuda dinámicamente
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

  def parse(args: Array[String]): AppConfig = {
    parseRec(args.toList, AppConfig())
  }

  def printHelp(): Unit = {
    println("Usage: run --input-file <file> [options]")
    println("Options:")
    optionsInfo.foreach { case (flag, desc) =>
      // Formato bonito alineado
      println(f"  $flag%-30s $desc")
    }
  }

  @tailrec
  private def parseRec(args: List[String], config: AppConfig): AppConfig = {
    args match {
      case Nil =>
        // Validación final: Si no pidió ayuda y falta el input -> Error
        if (!config.showHelp && config.inputFile.isEmpty) {
          throw new IllegalArgumentException("Missing required argument: --input-file")
        }
        config

      // --- HELP ---
      case "--help" :: _ | "-h" :: _ =>
        config.copy(showHelp = true)

      // --- INPUT ---
      case "--input-file" :: value :: tail =>
        parseRec(tail, config.copy(inputFile = value))

      case "--input-separator" :: value :: tail =>
        parseRec(tail, config.copy(inputSeparator = value.head))

      // --- OUTPUT ---
      case "--output-file" :: value :: tail =>
        parseRec(tail, config.copy(outputFile = Some(value)))

      case "--output-format" :: value :: tail =>
        parseRec(tail, config.copy(outputFormat = value))

      case "--output-separator" :: value :: tail =>
        parseRec(tail, config.copy(outputSeparator = value.head))

      case "--stdout" :: tail =>
        parseRec(tail, config.copy(outputFile = None))

      case "--headers" :: tail =>
        parseRec(tail, config.copy(showHeaders = true))

      // --- FILTROS ---
      case "--filter" :: colStr :: op :: valStr :: tail =>
        val colIndex = parseColumnIndex(colStr)
        val filter = ValueFilter(colIndex, op, valStr.toInt)
        parseRec(tail, config.copy(filters = config.filters :+ filter))

      case "--filter-is-empty" :: colStr :: tail =>
        val colIndex = parseColumnIndex(colStr)
        parseRec(tail, config.copy(filters = config.filters :+ EmptyFilter(colIndex)))

      case "--filter-is-not-empty" :: colStr :: tail =>
        val colIndex = parseColumnIndex(colStr)
        parseRec(tail, config.copy(filters = config.filters :+ NonEmptyFilter(colIndex)))

      // --- RANGO ---
      case "--range" :: fromStr :: toStr :: tail =>
        val from = Coordinate.fromString(fromStr)
        val to = Coordinate.fromString(toStr)
        parseRec(tail, config.copy(range = Some((from, to))))

      // --- ERROR ---
      case unknown :: _ =>
        throw new IllegalArgumentException(s"Unknown argument: $unknown")
    }
  }

  private def parseColumnIndex(colStr: String): Int = {
    Coordinate.fromString(colStr + "1").col
  }
}