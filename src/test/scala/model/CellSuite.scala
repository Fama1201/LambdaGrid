package model

// Importamos las herramientas de test
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

// Definimos nuestro conjunto de tests para "Cell"
class CellSuite extends AnyFunSuite with Matchers {

  // Un test individual
  test("NumberCell should correctly hold an integer value") {
    val number = 5
    val cell: Cell = NumberCell(number) // Creamos nuestra celda

    // "cell" debería ser una instancia de NumberCell
    cell shouldBe a [NumberCell]

    // Hacemos un "pattern match" para verificar el valor interno
    cell match {
      case NumberCell(value) => value shouldBe number
      case _ => fail("El tipo de celda no era NumberCell")
    }
  }

  test("FormulaCell should correctly hold the formula string") {
    val formula = "=A1+B2"
    val cell: Cell = FormulaCell(formula) // Creamos nuestra celda

    cell shouldBe a [FormulaCell]
    cell match {
      case FormulaCell(content) => content shouldBe formula
      case _ => fail("El tipo de celda no era FormulaCell")
    }
  }

  test("EmptyCell should be a singleton object") {
    val cell: Cell = EmptyCell
    cell shouldBe EmptyCell
  }
}