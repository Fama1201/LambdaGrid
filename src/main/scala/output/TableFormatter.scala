package output

import model._


trait TableFormatter {
  def format(table: Table, showHeaders: Boolean): String
}


abstract class AbstractTableFormatter extends TableFormatter {

  // Métodos que cada formato debe implementar a su manera
  def formatHeader(colNames: Seq[String]): String
  def formatRow(rowName: String, cells: Seq[String]): String
  def formatSeparator(colCount: Int): Option[String]

  // El algoritmo principal (común para todos)
  override def format(table: Table, showHeaders: Boolean): String = {
    if (table.cells.isEmpty) return ""

    // Calcular dimensiones
    val cols = table.cells.keys.map(_.col)
    val minCol = if (cols.isEmpty) 0 else cols.min
    val maxCol = if (cols.isEmpty) 0 else cols.max
    val rows = table.cells.keys.map(_.row).toSeq.distinct.sorted

    val sb = new StringBuilder()

    // Generar nombres de columnas (A, B, C...)
    val colNames = (minCol to maxCol).map(getColumnName)

    // Cabecera
    if (showHeaders) {
      sb.append(formatHeader(colNames))
      formatSeparator(colNames.length).foreach(sep => sb.append(sep))
    }

    // Filas
    for (row <- rows) {
      // Si no hay headers, el nombre de la fila está vacío
      val rowName = if (showHeaders) (row + 1).toString else ""

      val cellValues = (minCol to maxCol).map { col =>
        cellToString(table.getCell(Coordinate(row, col)))
      }

      sb.append(formatRow(rowName, cellValues))
    }

    sb.toString()
  }

  // Utilidades compartidas
  private def getColumnName(index: Int): String = {
    if (index < 26) ('A' + index).toChar.toString
    else {
      val first = ('A' + (index / 26) - 1).toChar
      val second = ('A' + (index % 26)).toChar
      s"$first$second"
    }
  }

  protected def cellToString(cell: Cell): String = cell match {
    case NumberCell(v) => v.toString
    case FormulaCell(f) => f
    case EmptyCell => ""
  }
}


class CsvFormatter(separator: Char) extends AbstractTableFormatter {

  override def formatHeader(colNames: Seq[String]): String = {
    separator + colNames.mkString(separator.toString) + "\n"
  }

  override def formatRow(rowName: String, cells: Seq[String]): String = {
    // Interpolación para evitar warnings de tipos
    val prefix = if (rowName.nonEmpty) s"$rowName$separator" else ""
    prefix + cells.mkString(separator.toString) + "\n"
  }

  override def formatSeparator(colCount: Int): Option[String] = None
}


class MarkdownFormatter extends AbstractTableFormatter {

  override def formatHeader(colNames: Seq[String]): String = {
    "|   | " + colNames.mkString(" | ") + " |\n"
  }

  override def formatSeparator(colCount: Int): Option[String] = {
    val dashes = List.fill(colCount)("---").mkString("|")
    Some("|---|" + dashes + "|\n")
  }

  override def formatRow(rowName: String, cells: Seq[String]): String = {
    val rowPrefix = if (rowName.trim.nonEmpty) s"| $rowName | " else "| "
    rowPrefix + cells.mkString(" | ") + " |\n"
  }
}