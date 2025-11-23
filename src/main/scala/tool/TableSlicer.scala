package tool

import model.{Table, Coordinate}

class TableSlicer {

  /**
   * Recorta la tabla para mantener solo las celdas dentro del rectángulo
   * definido por dos coordenadas (inclusive).
   */
  def slice(table: Table, c1: Coordinate, c2: Coordinate): Table = {
    // 1. Calcular los límites reales del rectángulo (Min y Max)
    // Esto permite que el usuario ponga las coordenadas en cualquier orden.
    val minRow = math.min(c1.row, c2.row)
    val maxRow = math.max(c1.row, c2.row)
    val minCol = math.min(c1.col, c2.col)
    val maxCol = math.max(c1.col, c2.col)

    // 2. Filtrar las celdas
    // Recorremos el mapa de celdas de la tabla original
    val newCells = table.cells.filter { case (coord, _) =>
      // Mantenemos la celda SI Y SOLO SI está dentro de los límites
      coord.row >= minRow && coord.row <= maxRow &&
        coord.col >= minCol && coord.col <= maxCol
    }

    // 3. Devolver la nueva tabla recortada
    Table(newCells)
  }
}