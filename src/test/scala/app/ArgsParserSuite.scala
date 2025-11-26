package app

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import filter._
import model.Coordinate

class ArgsParserSuite extends AnyFunSuite with Matchers {

  test("ArgsParser should parse input file correctly") {
    val args = Array("--input-file", "data.csv")
    val config = ArgsParser.parse(args)
    config.inputFile shouldBe "data.csv"
  }

  test("ArgsParser should parse multiple flags") {
    val args = Array(
      "--input-file", "data.csv",
      "--output-format", "md",
      "--headers"
    )
    val config = ArgsParser.parse(args)

    config.inputFile shouldBe "data.csv"
    config.outputFormat shouldBe "md"
    config.showHeaders shouldBe true
  }

  test("ArgsParser should parse filters") {
    // --filter A > 10
    val args = Array("--input-file", "in.csv", "--filter", "A", ">", "10")
    val config = ArgsParser.parse(args)

    config.filters should have size 1
    config.filters.head shouldBe ValueFilter(0, ">", 10)
  }

  test("ArgsParser should detect --help flag") {
    val args = Array("--help")
    val config = ArgsParser.parse(args)
    config.showHelp shouldBe true
  }

  test("ArgsParser should throw exception if input file is missing (and not help)") {
    val args = Array("--output-format", "csv")
    assertThrows[IllegalArgumentException] {
      ArgsParser.parse(args)
    }
  }
}