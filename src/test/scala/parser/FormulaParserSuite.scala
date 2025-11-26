package parser

import model.ast._
import model.Coordinate
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class FormulaParserSuite extends AnyFunSuite with Matchers {

  // Instanciamos con los operadores por defecto
  val parser = new FormulaParser()

  test("FormulaParser should parse simple number") {
    parser.parse("=123") shouldBe NumberLiteral(123)
  }

  test("FormulaParser should parse cell reference") {
    parser.parse("=A1") shouldBe CellReference(Coordinate(0, 0))
  }

  test("FormulaParser should parse binary operation (+)") {
    parser.parse("=1+2") shouldBe BinaryOperation("+", NumberLiteral(1), NumberLiteral(2))
  }

  test("FormulaParser should parse binary operation with references") {
    parser.parse("=A1*B2") shouldBe BinaryOperation("*", CellReference(Coordinate(0, 0)), CellReference(Coordinate(1, 1)))
  }

  test("FormulaParser should fail on unknown operator if restricted") {
    // Prueba de extensibilidad: Creamos un parser que SOLO sabe sumar
    val limitedParser = new FormulaParser(Set('+'))

    // Debería fallar o parsear incorrectamente si intenta usar '-'
    // En tu implementación actual, al no encontrar el op, intenta parsear "1-2" como coordenada o numero y falla
    assertThrows[IllegalArgumentException] {
      limitedParser.parse("=1-2")
    }
  }
}