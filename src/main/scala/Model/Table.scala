package model

/**
 * Representa la hoja de cálculo completa.
 *
 * Es una clase inmutable. Operaciones como 'putCell'
 * no modifican esta tabla, sino que devuelven una
 * NUEVA instancia de Table con el cambio aplicado.
 *
 * @param cells Un mapa que almacena solo las celdas
 * que no están vacías.
 */
case class Table(cells: Map[Coordinate, Cell]) {

  /**
   * Obtiene la celda en una coordenada específica.
   * Si la coordenada no se encuentra en nuestro mapa,
   * devolvemos EmptyCell por defecto.
   *
   * @param coord La coordenada (ej. A1, B2)
   * @return La Celda en esa coordenada (o EmptyCell)
   */
  def getCell(coord: Coordinate): Cell = {
    cells.getOrElse(coord, EmptyCell)
  }

  /**
   * "Coloca" una celda en una coordenada.
   * Devuelve una NUEVA instancia de Table con la celda añadida.
   * La tabla original no se modifica.
   *
   * @param coord La coordenada donde poner la celda
   * @param cell  La celda a poner
   * @return Una nueva Tabla con la celda actualizada
   */
  def putCell(coord: Coordinate, cell: Cell): Table = {
    // .updated() en un Map inmutable devuelve un NUEVO Map
    val newCells = cells.updated(coord, cell)
    // Creamos una nueva Table con ese nuevo Map
    this.copy(cells = newCells)
  }
}

/**
 * Objeto Acompañante (Companion Object) para Table.
 * Útil para poner métodos de "fábrica" (constructores).
 */
object Table {
  /**
   * Un constructor de conveniencia para crear
   * una Tabla vacía.
   */
  def empty: Table = Table(Map.empty[Coordinate, Cell])
}