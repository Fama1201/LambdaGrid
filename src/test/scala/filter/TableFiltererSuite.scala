package filter

import model._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class TableFiltererSuite extends AnyFunSuite with Matchers {

  // Una tabla de prueba simple:
  // Fila 0: 10
  // Fila 1: 20
  // Fila 2: 5
  val table = Table.empty
    .putCell(Coordinate(0, 0), NumberCell(10))
    .putCell(Coordinate(1, 0), NumberCell(20))
    .putCell(Coordinate(2, 0), NumberCell(5))

  val filterer = new TableFilterer()

  test("TableFilterer should remove rows that do not match the filter") {
    // Regla: Columna 0 > 8
    // Deberían quedar: Fila 0 (10) y Fila 1 (20). Fila 2 (5) debe morir.
    val filters = Seq(ValueFilter(0, ">", 8))

    val result = filterer.apply(table, filters)

    // Verificaciones
    result.getCell(Coordinate(0, 0)) shouldBe NumberCell(10) // Vive
    result.getCell(Coordinate(1, 0)) shouldBe NumberCell(20) // Vive
    result.getCell(Coordinate(2, 0)) shouldBe EmptyCell    // Muere (ahora es vacía)
  }

  test("TableFilterer should apply multiple filters (AND logic)") {
    // Regla 1: Columna 0 > 8  (Quedan 10 y 20)
    // Regla 2: Columna 0 < 15 (Quedan 10 y 5)
    // INTERSECCIÓN (AND): Solo debería quedar el 10.
    val filters = Seq(
      ValueFilter(0, ">", 8),
      ValueFilter(0, "<", 15)
    )

    val result = filterer.apply(table, filters)

    result.getCell(Coordinate(0, 0)) shouldBe NumberCell(10) // Vive
    result.getCell(Coordinate(1, 0)) shouldBe EmptyCell    // Muere por regla 2
    result.getCell(Coordinate(2, 0)) shouldBe EmptyCell    // Muere por regla 1
  }
  test("TableFilterer should filter empty and non-empty cells correctly") {
    // A1: 10,  A2: (vacio), A3: 5
    val tableWithEmpty = Table.empty
      .putCell(Coordinate(0, 0), NumberCell(10))
      // (1,0) lo dejamos vacio
      .putCell(Coordinate(2, 0), NumberCell(5))

    // 1. Probar --filter-is-empty (Debería quedarse solo con la fila 1)
    val emptyFilter = Seq(EmptyFilter(0))
    val resultEmpty = filterer.apply(tableWithEmpty, emptyFilter)

    resultEmpty.getCell(Coordinate(1, 0)) shouldBe EmptyCell // La fila vacía persiste
    resultEmpty.getCell(Coordinate(0, 0)) shouldBe EmptyCell // La fila con valor 10 desaparece (se vuelve vacía)

    // 2. Probar --filter-is-not-empty (Deberían quedar fila 0 y 2)
    val nonEmptyFilter = Seq(NonEmptyFilter(0))
    val resultNonEmpty = filterer.apply(tableWithEmpty, nonEmptyFilter)

    resultNonEmpty.getCell(Coordinate(0, 0)) shouldBe NumberCell(10)
    resultNonEmpty.getCell(Coordinate(1, 0)) shouldBe EmptyCell // La fila vacía fue eliminada
    resultNonEmpty.getCell(Coordinate(2, 0)) shouldBe NumberCell(5)
  }
}