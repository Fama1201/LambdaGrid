package model.ast

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class OperatorSuite extends AnyFunSuite with Matchers {

  // --- Success Scenarios ---

  test("Add operator should sum two integers") {
    Add(10, 5) shouldBe 15
  }

  test("Sub operator should subtract two integers") {
    Sub(10, 5) shouldBe 5
  }

  test("Mul operator should multiply two integers") {
    Mul(10, 5) shouldBe 50
  }

  test("Div operator should divide two integers") {
    Div(10, 2) shouldBe 5
  }

  test("Operators should declare correct precedence") {
    // Multiplication and Division (2) > Addition and Subtraction (1)
    Mul.precedence should be > Add.precedence
    Div.precedence should be > Sub.precedence

    Add.precedence shouldBe Sub.precedence
    Mul.precedence shouldBe Div.precedence
  }

  test("Operators should have correct string symbols") {
    Add.symbol shouldBe "+"
    Sub.symbol shouldBe "-"
    Mul.symbol shouldBe "*"
    Div.symbol shouldBe "/"
  }

  // --- Edge Cases & Failure Scenarios ---

  test("Div operator should throw ArithmeticException on division by zero") {
    // This logic resides in the Operator object itself, independent of the Evaluator.
    assertThrows[ArithmeticException] {
      Div(10, 0)
    }
  }

  test("Sub operator should handle negative results") {
    Sub(5, 10) shouldBe -5
  }
}