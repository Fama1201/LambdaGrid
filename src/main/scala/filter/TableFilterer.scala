package filter

import model.{Table, Coordinate}

class TableFilterer {

  /**
   * Aplica una lista de filtros a una tabla.
   * Devuelve una NUEVA tabla con las filas eliminadas.
   */
  def apply(table: Table, filters: Seq[RowFilter]): Table = {
    // Optimización: Si no hay filtros, devolvemos la tabla original tal cual.
    if (filters.isEmpty) return table

    // 1. Identificar qué filas existen en la tabla.
    // table.cells.keys nos da todas las Coordenadas (A1, B1, A2...)
    // .map(_.row) extrae solo el número de fila (0, 0, 1...)
    // .toSet elimina duplicados. Ahora tenemos la lista de filas únicas.
    val rowIndices = table.cells.keys.map(_.row).toSet

    // 2. Decidir qué filas SOBREVIVEN.
    // Usamos .filter sobre los índices.
    val validRows = rowIndices.filter { rowIndex =>
      // Magia de Scala: .forall
      // Verifica que el predicado se cumpla para TODOS los elementos de la lista.
      // "¿Para esta fila, TODOS los filtros dicen 'keep'?"
      filters.forall(filter => filter.keep(table, rowIndex))
    }

    // 3. Construir la nueva data de la tabla.
    // Filtramos el mapa original de celdas.
    // Solo dejamos las celdas cuya fila esté en nuestro set de 'validRows'.
    val newCells = table.cells.filter { case (coord, _) =>
      validRows.contains(coord.row)
    }

    // 4. Devolvemos la nueva tabla
    Table(newCells)
  }
}