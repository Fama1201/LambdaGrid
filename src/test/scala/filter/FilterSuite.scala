package filter

import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class FilterSuite extends AnyFunSuite with Matchers {

  test("ValueFilter should keep rows matching the condition (> 10)") {
    // 1. Arrange
    // Creamos una tabla pequeña:
    // Fila 0: A=5  (Debería irse)
    // Fila 1: A=15 (Debería quedarse)
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(5))
      .putCell(Coordinate(1, 0), NumberCell(15))

    // Filtro: Columna A (índice 0) > 10
    val filter = ValueFilter(colIndex = 0, operator = ">", value = 10)

    // 2. Act & 3. Assert
    // Fila 0 (valor 5) -> No pasa (>10)
    filter.keep(table, 0) shouldBe false

    // Fila 1 (valor 15) -> Sí pasa (>10)
    filter.keep(table, 1) shouldBe true
  }

  test("ValueFilter should handle equality (==)") {
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(5))

    val filter = ValueFilter(0, "==", 5)

    filter.keep(table, 0) shouldBe true
  }
  test("EmptyFilter should only keep rows with empty cells in the target column") {
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(1)) // Fila 0: Tiene valor (Eliminar)
    // Fila 1: Está vacía (Mantener)

    val filter = EmptyFilter(0) // Filtrar si col 0 está vacía

    filter.keep(table, 0) shouldBe false
    filter.keep(table, 1) shouldBe true
  }

  test("NonEmptyFilter should remove rows with empty cells") {
    val table = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(1)) // Fila 0: Valor (Mantener)
    // Fila 1: Vacía (Eliminar)

    val filter = NonEmptyFilter(0)

    filter.keep(table, 0) shouldBe true
    filter.keep(table, 1) shouldBe false
  }
}