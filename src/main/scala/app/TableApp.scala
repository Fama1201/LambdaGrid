package app

import loader.{TableLoader, FileSource}
import parser.FormulaParser
import evaluator.FormulaEvaluator
import filter.{TableFilterer, RowFilter} 
import tool.TableSlicer
import output.{TableFormatter, OutputDestination} 
import model.{Table, FormulaCell, Coordinate}

class TableApp(
                loader: TableLoader,
                parser: FormulaParser,
                evaluator: FormulaEvaluator,
                filterer: TableFilterer,
                slicer: TableSlicer
              ) {


  def run(
           inputPath: String,
           filters: Seq[RowFilter],
           range: Option[(Coordinate, Coordinate)],
           formatter: TableFormatter,     // Inyectado al momento de ejecutar
           destination: OutputDestination, // Inyectado al momento de ejecutar
           showHeaders: Boolean
         ): Unit = {

    val rawTable = loader.load(FileSource(inputPath))

    val evaluatedCells = rawTable.cells.map { case (coord, cell) =>
      cell match {
        case f: FormulaCell =>
          try {
            val ast = parser.parse(f.content)
            (coord, evaluator.evaluate(ast, rawTable))
          } catch {
            case _: ArithmeticException | _: IllegalArgumentException | _: RuntimeException =>
              (coord, FormulaCell("<ERROR>"))
          }
        case other => (coord, other)
      }
    }
    val evaluatedTable = Table(evaluatedCells)

    val filteredTable = filterer.apply(evaluatedTable, filters)

    val finalTable = range match {
      case Some((from, to)) => slicer.slice(filteredTable, from, to)
      case None => filteredTable
    }

    val outputText = formatter.format(finalTable, showHeaders)

    destination.write(outputText)
  }
}