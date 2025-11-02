package model


case class Coordinate(row: Int, col: Int)


object Coordinate {

  def fromString(s: String): Coordinate = {
    // part.span(_.isLetter) divide el string en dos:
    // "AA1" -> ("AA", "1")
    val (colStr, rowStr) = s.span(_.isLetter)

    // Convertimos el string de la fila "1" a un Int 0
    // "4" -> 4 -> 3 (porque la spec dice que las filas empiezan en 1)
    val row = rowStr.toInt - 1

    // Convertimos el string de la columna "AA" a un Int 26
    // 'A' -> 0, 'B' -> 1, ..., 'Z' -> 25, 'AA' -> 26
    val col = colStr.toUpperCase.foldLeft(0) { (acc, char) =>
      (acc * 26) + (char - 'A') + 1
    } - 1 // Restamos 1 al final para que sea 0-based

    Coordinate(row, col)
  }
}