package output

import model._

/**
 * Contrato para convertir una Table en un String.
 */
trait TableFormatter {
  // Aceptamos el booleano showHeaders
  def format(table: Table, showHeaders: Boolean): String
}

/**
 * Formatea la tabla como CSV (Comma Separated Values).
 */
class CsvFormatter(separator: Char) extends TableFormatter {

  def format(table: Table, showHeaders: Boolean): String = {
    if (table.cells.isEmpty) return ""

    // 1. Calcular columnas máximas (para saber cuántas comas poner)
    val maxCol = table.cells.keys.map(_.col).max
    val sb = new StringBuilder()

    // HEADER DE COLUMNAS (A, B, C...)
    if (showHeaders) {
      sb.append("") // Espacio vacío esquina
      for (col <- 0 to maxCol) {
        sb.append(separator)
        sb.append(getColumnName(col))
      }
      sb.append("\n")
    }

    // FILAS: Iteramos SOLO sobre las filas que existen (Fix fila fantasma)
    // Obtenemos todos los indices de fila únicos y ordenados
    val rows = table.cells.keys.map(_.row).toSeq.distinct.sorted

    for (row <- rows) {
      // HEADER DE FILA (1, 2, 3...)
      if (showHeaders) {
        sb.append(row + 1)
        sb.append(separator)
      }

      val rowStrings = (0 to maxCol).map { col =>
        val cell = table.getCell(Coordinate(row, col))
        cellToString(cell)
      }
      sb.append(rowStrings.mkString(separator.toString))
      sb.append("\n")
    }

    sb.toString()
  }

  private def cellToString(cell: Cell): String = cell match {
    case NumberCell(v) => v.toString
    case FormulaCell(f) => f
    case EmptyCell => ""
  }

  private def getColumnName(index: Int): String = {
    if (index < 26) ('A' + index).toChar.toString
    else {
      val first = ('A' + (index / 26) - 1).toChar
      val second = ('A' + (index % 26)).toChar
      s"$first$second"
    }
  }
}

/**
 * Formatea la tabla como Markdown.
 * ESTA ES LA CLASE QUE TE FALTABA ABAJO
 */
class MarkdownFormatter extends TableFormatter {

  def format(table: Table, showHeaders: Boolean): String = {
    if (table.cells.isEmpty) return ""

    val maxCol = table.cells.keys.map(_.col).max
    val sb = new StringBuilder()

    // HEADER DE COLUMNAS
    if (showHeaders) {
      sb.append("|   ") // Esquina vacía
      for (col <- 0 to maxCol) {
        sb.append(s"| ${getColumnName(col)} ")
      }
      sb.append("|\n")

      // Línea separadora
      sb.append("|---|")
      for (_ <- 0 to maxCol) sb.append("---|")
      sb.append("\n")
    }

    // FILAS: Iteramos SOLO sobre las filas que existen (Fix fila fantasma)
    val rows = table.cells.keys.map(_.row).toSeq.distinct.sorted

    for (row <- rows) {
      // HEADER DE FILA
      if (showHeaders) {
        // Fix barra vertical faltante: "| 1 |"
        sb.append(s"| ${row + 1} | ")
      } else {
        sb.append("| ")
      }

      val rowStrings = (0 to maxCol).map { col =>
        val cell = table.getCell(Coordinate(row, col))
        cellToString(cell)
      }

      if (!showHeaders) {
        sb.append(rowStrings.mkString(" | ") + " |\n")
        // Si no hay headers, MD necesita una línea separadora después de la primera fila visual
        if (rows.nonEmpty && row == rows.head) {
          val separatorLine = (0 to maxCol).map(_ => "---").mkString(" | ")
          sb.append("| " + separatorLine + " |\n")
        }
      } else {
        sb.append(rowStrings.mkString(" | ") + " |\n")
      }
    }

    sb.toString()
  }

  private def cellToString(cell: Cell): String = cell match {
    case NumberCell(v) => v.toString
    case FormulaCell(f) => f
    case EmptyCell => " "
  }

  private def getColumnName(index: Int): String = {
    if (index < 26) ('A' + index).toChar.toString
    else {
      val first = ('A' + (index / 26) - 1).toChar
      val second = ('A' + (index % 26)).toChar
      s"$first$second"
    }
  }
}