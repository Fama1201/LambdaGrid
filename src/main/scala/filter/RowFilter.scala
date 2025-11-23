package filter

import model.{Table, Coordinate, NumberCell, EmptyCell}

/**
 * Contrato (Interface) para cualquier filtro de filas.
 * Define la "estrategia" para decidir si una fila se queda o se va.
 */
trait RowFilter {
  /**
   * Decide si una fila debe mantenerse en la tabla.
   * @param table La tabla completa
   * @param rowIndex El índice de la fila que estamos evaluando
   * @return true si la fila se queda, false si se elimina.
   */
  def keep(table: Table, rowIndex: Int): Boolean
}

/**
 * Estrategia 1: Comparación de valores numéricos.
 * Ej: "Columna 0 > 10"
 */
case class ValueFilter(colIndex: Int, operator: String, value: Int) extends RowFilter {

  def keep(table: Table, rowIndex: Int): Boolean = {
    // 1. Buscamos la celda
    val cell = table.getCell(Coordinate(rowIndex, colIndex))

    // 2. Extraemos el valor (solo si es número)
    val cellValue = cell match {
      case NumberCell(v) => v
      case _ => return false // Si no es número, no pasa la comparación matemática
    }

    // 3. Comparamos según el operador
    operator match {
      case ">"  => cellValue > value
      case "<"  => cellValue < value
      case ">=" => cellValue >= value
      case "<=" => cellValue <= value
      case "==" => cellValue == value
      case "!=" => cellValue != value
      case _    => false // Operador desconocido
    }
  }
}

/**
 * Estrategia 2: Filtro de vacío.
 * Mantiene la fila SOLO si la celda en esa columna ESTÁ vacía.
 * Ej: "Quiero ver las filas donde no se ha rellenado el campo 'Nombre'"
 */
case class EmptyFilter(colIndex: Int) extends RowFilter {
  def keep(table: Table, rowIndex: Int): Boolean = {
    val cell = table.getCell(Coordinate(rowIndex, colIndex))
    cell == EmptyCell
  }
}

/**
 * Estrategia 3: Filtro de NO vacío.
 * Mantiene la fila SOLO si la celda en esa columna TIENE algo.
 * Ej: "Borrar todas las filas que no tengan ID"
 */
case class NonEmptyFilter(colIndex: Int) extends RowFilter {
  def keep(table: Table, rowIndex: Int): Boolean = {
    val cell = table.getCell(Coordinate(rowIndex, colIndex))
    cell != EmptyCell
  }
}