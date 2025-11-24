package app

import model.Coordinate
import filter._
import scala.annotation.tailrec

object ArgsParser {

  def parse(args: Array[String]): AppConfig = {
    // Convertimos el Array a List para poder usar pattern matching recursivo
    parseRec(args.toList, AppConfig())
  }

  @tailrec
  private def parseRec(args: List[String], config: AppConfig): AppConfig = {
    args match {
      // CASO BASE: Lista vacía (terminamos)
      case Nil =>
        if (config.inputFile.isEmpty) throw new IllegalArgumentException("Missing required argument: --input-file")
        config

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

      // --- FILTROS (El más complejo) ---
      // Sintaxis: --filter [COL] [OP] [VAL] (consume 4 tokens)
      case "--filter" :: colStr :: op :: valStr :: tail =>
        val colIndex = parseColumnIndex(colStr)
        val filter = ValueFilter(colIndex, op, valStr.toInt)
        // Añadimos el nuevo filtro a la lista existente
        parseRec(tail, config.copy(filters = config.filters :+ filter))

      case "--filter-is-empty" :: colStr :: tail =>
        val colIndex = parseColumnIndex(colStr)
        parseRec(tail, config.copy(filters = config.filters :+ EmptyFilter(colIndex)))

      case "--filter-is-not-empty" :: colStr :: tail =>
        val colIndex = parseColumnIndex(colStr)
        parseRec(tail, config.copy(filters = config.filters :+ NonEmptyFilter(colIndex)))

      // --- RANGO ---
      // Sintaxis: --range A1 B2
      case "--range" :: fromStr :: toStr :: tail =>
        val from = Coordinate.fromString(fromStr)
        val to = Coordinate.fromString(toStr)
        parseRec(tail, config.copy(range = Some((from, to))))

      // --- ERROR ---
      case unknown :: _ =>
        throw new IllegalArgumentException(s"Unknown argument: $unknown")
    }
  }

  /**
   * Ayudante para convertir letra de columna ("A", "B", "AA") a índice (0, 1, 26).
   * Usamos el truco de Coordinate.fromString("A" + "1") -> Coordinate(0, 0) -> .col
   */
  private def parseColumnIndex(colStr: String): Int = {
    // Si el usuario pone "A", lo convertimos a "A1" para usar nuestra lógica existente
    Coordinate.fromString(colStr + "1").col
  }
}