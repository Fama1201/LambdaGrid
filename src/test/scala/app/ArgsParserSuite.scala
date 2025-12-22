package app

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import filter._
import model.Coordinate

class ArgsParserSuite extends AnyFunSuite with Matchers {
  
  test("ArgsParser should parse minimal mandatory arguments") {
    val args = Array("--input-file", "data.csv")
    val config = ArgsParser.parse(args)

    config.inputFile shouldBe "data.csv"
    config.showHelp shouldBe false
  }

  test("ArgsParser should parse all options correctly") {
    val args = Array(
      "--input-file", "input.csv",
      "--output-file", "output.md",
      "--output-format", "md",
      "--input-separator", ";",
      "--output-separator", "|",
      "--headers",
      "--range", "A1", "C10",
      "--filter", "A", ">", "10",
      "--filter-is-empty", "B"
    )

    val config = ArgsParser.parse(args)

    config.inputFile shouldBe "input.csv"
    config.outputFile shouldBe Some("output.md")
    config.outputFormat shouldBe "md"
    config.inputSeparator shouldBe ';'
    config.outputSeparator shouldBe '|'
    config.showHeaders shouldBe true
    config.range shouldBe Some((Coordinate(0, 0), Coordinate(9, 2))) // A1 (0,0) -> C10 (9,2)

    // Verify filters
    config.filters should have size 2
    config.filters(0) shouldBe ValueFilter(0, Gt, 10)
    config.filters(1) shouldBe EmptyFilter(1)
  }

  test("ArgsParser should handle help flag and ignore validity of other args") {
    // Help flag should bypass mandatory argument checks
    val args = Array("--help")
    val config = ArgsParser.parse(args)

    config.showHelp shouldBe true
  }

  // --- Failure Scenarios ---

  test("ArgsParser should throw exception if mandatory --input-file is missing") {
    val args = Array("--headers", "--stdout")
    val error = intercept[IllegalArgumentException] {
      ArgsParser.parse(args)
    }
    error.getMessage should include ("Missing required argument")
  }

  test("ArgsParser should throw exception on unknown arguments") {
    val args = Array("--input-file", "test.csv", "--unknown-flag")
    val error = intercept[IllegalArgumentException] {
      ArgsParser.parse(args)
    }
    error.getMessage should include ("Unknown argument")
  }

  test("ArgsParser should throw exception if flag argument is missing value") {
    // Flag at the end without a value
    val args = Array("--input-file")

    assertThrows[IllegalArgumentException] {
      ArgsParser.parse(args)
    }
  }

  test("ArgsParser should throw exception for malformed --range") {
    // Range requires 2 coordinates, only 1 provided
    val args = Array("--input-file", "t.csv", "--range", "A1")
    assertThrows[IllegalArgumentException] {
      ArgsParser.parse(args)
    }
  }

  test("ArgsParser should throw exception for incomplete --filter") {
    // Filter requires 3 parts (Col, Op, Val), missing parts here
    val args = Array("--input-file", "t.csv", "--filter", "A", ">")
    assertThrows[IllegalArgumentException] {
      ArgsParser.parse(args)
    }
  }

  test("ArgsParser should throw exception for invalid comparator in --filter") {
    // '??' is not a valid operator
    val args = Array("--input-file", "t.csv", "--filter", "A", "??", "10")
    val error = intercept[IllegalArgumentException] {
      ArgsParser.parse(args)
    }
    error.getMessage should include ("Unknown comparator")
  }

  test("ArgsParser should throw exception for non-integer value in --filter") {
    // 'ten' is not a number
    val args = Array("--input-file", "t.csv", "--filter", "A", ">", "ten")
    assertThrows[NumberFormatException] {
      ArgsParser.parse(args)
    }
  }
}