package app

import model._
import model.ast._
import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import loader.TableLoader
import parser.FormulaParser
import evaluator.FormulaEvaluator
import filter.TableFilterer
import tool.TableSlicer
import output.{TableFormatter, OutputDestination}

class TableAppSuite extends AnyFunSuite with Matchers {

  val mockLoader = new TableLoader {
    def load(source: loader.InputSource) = Table.empty
      .putCell(Coordinate(0,0), FormulaCell("=FAIL"))
  }

  val sabotageEvaluator = new FormulaEvaluator(new FormulaParser()) {
    override def evaluate(expr: Expression, table: Table, visited: Set[Coordinate]): Cell = {
      throw new RuntimeException("Boom!")
    }
  }

  val dummyParser = new FormulaParser()
  val dummyFilterer = new TableFilterer()
  val dummySlicer = new TableSlicer()
  val dummyFormatter = new TableFormatter {
    def format(t: Table, h: Boolean) = "Result"
  }
  val dummyOutput = new OutputDestination {
    def write(c: String): Unit = {}
  }

  test("TableApp should catch exceptions during evaluation and mark cells as <ERROR>") {
    val app = new TableApp(mockLoader, dummyParser, sabotageEvaluator, dummyFilterer, dummySlicer)

    var capturedOutput = ""
    val spyFormatter = new TableFormatter {
      def format(t: Table, h: Boolean) = {
        // Aquí es donde verificamos si el manejo de errores funcionó
        val cell = t.getCell(Coordinate(0,0))
        cell match {
          case FormulaCell(content) => content shouldBe "<ERROR>"
          case _ => fail("Cell should be an error formula")
        }
        "Done"
      }
    }

    app.run("dummy.csv", Seq.empty, None, spyFormatter, dummyOutput, false)
  }
}