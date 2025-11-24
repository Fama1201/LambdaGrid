package output

import model._

/**
 * Contrato para convertir una Table en un String.
 */
trait TableFormatter {
  def format(table: Table): String
}

/**
 * Formatea la tabla como CSV (Comma Separated Values).
 */
class CsvFormatter(separator: Char) extends TableFormatter {

  def format(table: Table): String = {
    if (table.cells.isEmpty) return ""

    // 1. Calcular dimensiones
    val maxRow = table.cells.keys.map(_.row).max
    val maxCol = table.cells.keys.map(_.col).max

    val sb = new StringBuilder()

    // 2. Iterar por cada fila (0 hasta maxRow)
    for (row <- 0 to maxRow) {
      val rowStrings = (0 to maxCol).map { col =>
        val cell = table.getCell(Coordinate(row, col))
        cellToString(cell)
      }
      // Unimos las celdas con el separador y añadimos salto de línea
      sb.append(rowStrings.mkString(separator.toString))
      sb.append("\n")
    }

    sb.toString()
  }

  private def cellToString(cell: Cell): String = cell match {
    case NumberCell(v) => v.toString
    case FormulaCell(f) => f // Imprimimos la fórmula tal cual
    case EmptyCell => ""
  }
}

/**
 * Formatea la tabla como Markdown.
 */
class MarkdownFormatter extends TableFormatter {

  def format(table: Table): String = {
    if (table.cells.isEmpty) return ""

    val maxRow = table.cells.keys.map(_.row).max
    val maxCol = table.cells.keys.map(_.col).max
    val sb = new StringBuilder()

    // Iterar filas
    for (row <- 0 to maxRow) {
      val rowStrings = (0 to maxCol).map { col =>
        val cell = table.getCell(Coordinate(row, col))
        cellToString(cell)
      }
      // Formato: | celda | celda |
      sb.append("| " + rowStrings.mkString(" | ") + " |\n")

      // Truco: Si es la primera fila, añadimos la línea separadora de Markdown
      // |---|---|
      if (row == 0) {
        val separatorLine = (0 to maxCol).map(_ => "---").mkString(" | ")
        sb.append("| " + separatorLine + " |\n")
      }
    }

    sb.toString()
  }

  private def cellToString(cell: Cell): String = cell match {
    case NumberCell(v) => v.toString
    case FormulaCell(f) => f
    case EmptyCell => " " // En MD queda mejor un espacio que nada
  }
}