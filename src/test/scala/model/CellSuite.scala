package model

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class CellSuite extends AnyFunSuite with Matchers {

  // --- Success Scenarios: Creation & Pattern Matching ---

  test("NumberCell should correctly hold and extract an integer value") {
    val number = 5
    val cell: Cell = NumberCell(number)

    // Verify type hierarchy
    cell shouldBe a [NumberCell]

    // Verify pattern matching extraction
    cell match {
      case NumberCell(value) => value shouldBe number
      case _ => fail("Cell type was not NumberCell")
    }
  }

  test("FormulaCell should correctly hold the raw formula string") {
    val formula = "=A1+B2"
    val cell: Cell = FormulaCell(formula)

    cell shouldBe a [FormulaCell]

    cell match {
      case FormulaCell(content) => content shouldBe formula
      case _ => fail("Cell type was not FormulaCell")
    }
  }

  test("EmptyCell should be a singleton object") {
    val cell: Cell = EmptyCell
    cell shouldBe EmptyCell
  }

  // --- Structural Equality & Immutability (Case Class Behavior) ---

  test("Cells should support structural equality (equals/hashCode)") {
    // Case classes provide automatic equals/hashCode implementation.
    // This test ensures we haven't broken that contract manually.

    // Numbers
    NumberCell(10) shouldBe NumberCell(10)
    NumberCell(10) should not be NumberCell(99)

    // Formulas
    FormulaCell("=A1") shouldBe FormulaCell("=A1")
    FormulaCell("=A1") should not be FormulaCell("=B2")

    // Empty
    EmptyCell shouldBe EmptyCell
  }

  test("EmptyCell should maintain singleton identity") {
    // In Scala, object equality (eq) checks reference identity.
    // EmptyCell is a case object, so there is only one instance in memory.
    val instance1 = EmptyCell
    val instance2 = EmptyCell

    instance1 should be (instance2) // Value equality
    (instance1 eq instance2) shouldBe true // Reference identity
  }
}