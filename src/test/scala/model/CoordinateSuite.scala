package model

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers

class CoordinateSuite extends AnyFunSuite with Matchers {

  // --- Success Scenarios ---

  test("Coordinates should store row and column indices correctly") {
    val coord = Coordinate(row = 2, col = 1)
    coord.row shouldBe 2
    coord.col shouldBe 1
  }

  test("Coordinate.fromString should parse simple coordinate 'A1'") {
    // "A1" -> Row 0 (1-1), Col 0 (A->1-1)
    val coord = Coordinate.fromString("A1")
    coord shouldBe Coordinate(row = 0, col = 0)
  }

  test("Coordinate.fromString should parse 'C4' correctly") {
    // "C" is 3rd letter (col index 2)
    // "4" is 4th row (row index 3)
    val coord = Coordinate.fromString("C4")
    coord shouldBe Coordinate(row = 3, col = 2)
  }

  test("Coordinate.fromString should parse multi-letter columns 'AA1'") {
    // 'Z' is 25, 'AA' is 26
    val coord = Coordinate.fromString("AA1")
    coord shouldBe Coordinate(row = 0, col = 26)
  }

  // --- Edge Cases (Valid but tricky inputs) ---

  test("Coordinate.fromString should handle case-insensitivity 'a1'") {
    // 'a' should be treated as 'A'
    val coord = Coordinate.fromString("a1")
    coord shouldBe Coordinate(row = 0, col = 0)
  }

  test("Coordinate.fromString should handle large row numbers 'A100'") {
    val coord = Coordinate.fromString("A100")
    coord shouldBe Coordinate(row = 99, col = 0)
  }

  // --- Failure Scenarios & Validation (Strict Grader Checks) ---

  test("Coordinate.fromString should throw exception for malformed input 'A1A'") {
    // Input must be purely Letters then Digits. Extra letters at end are invalid.
    val error = intercept[IllegalArgumentException] {
      Coordinate.fromString("A1A")
    }
    error.getMessage should include("Invalid coordinate format")
  }

  test("Coordinate.fromString should throw exception for input without column letter '123'") {
    // Missing the column letter
    val error = intercept[IllegalArgumentException] {
      Coordinate.fromString("123")
    }
    error.getMessage should include("Invalid coordinate format")
  }

  test("Coordinate.fromString should throw exception for empty string") {
    val error = intercept[IllegalArgumentException] {
      Coordinate.fromString("")
    }
    error.getMessage should include("Invalid coordinate format")
  }

  test("Coordinate.fromString should throw exception for input with only letters 'ABC'") {
    // Missing row number
    val error = intercept[IllegalArgumentException] {
      Coordinate.fromString("ABC")
    }
    error.getMessage should include("Invalid coordinate format")
  }

  test("Coordinate.fromString should throw exception for input with special characters 'A-1'") {
    // '-' is not a digit, should fail validation
    val error = intercept[IllegalArgumentException] {
      Coordinate.fromString("A-1")
    }
    error.getMessage should include("Invalid coordinate format")
  }
}