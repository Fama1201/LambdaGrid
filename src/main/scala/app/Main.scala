package app

import loader.CsvLoader
import parser.FormulaParser
import evaluator.FormulaEvaluator
import filter.TableFilterer
import tool.TableSlicer
import output.{CsvFormatter, MarkdownFormatter, ConsoleOutput, FileOutput}
import model.{Table, NumberCell, FormulaCell, Coordinate}

object Main {
  def main(args: Array[String]): Unit = {
    try {
      val config = ArgsParser.parse(args)
      if (config.showHelp) {
        ArgsParser.printHelp()
        System.exit(0)
      }

      println(s"Loading file: ${config.inputFile}...")
      val loader = new CsvLoader(config.inputSeparator)
      val rawTable = loader.load(config.inputFile)

      println("Evaluating formulas...")
      val parser = new FormulaParser()
      val evaluator = new FormulaEvaluator(parser)

      // CAMBIO: Manejo de errores durante la evaluación
      val evaluatedCells = rawTable.cells.map { case (coord, cell) =>
        cell match {
          case f: FormulaCell =>
            try {
              val ast = parser.parse(f.content)
              // Ahora evaluate devuelve una Cell directamente
              val resultCell = evaluator.evaluate(ast, rawTable)
              (coord, resultCell)
            } catch {
              case e: Exception =>
                // Requisito: Reportar el error en la celda
                (coord, FormulaCell("<ERROR>"))
            }
          case other => (coord, other)
        }
      }
      val evaluatedTable = Table(evaluatedCells)

      println("Applying filters...")
      val filterer = new TableFilterer()
      val filteredTable = filterer.apply(evaluatedTable, config.filters)

      val finalTable = config.range match {
        case Some((from, to)) =>
          println(s"Slicing range ${from} to ${to}...")
          new TableSlicer().slice(filteredTable, from, to)
        case None => filteredTable
      }

      val formatter = config.outputFormat match {
        case "csv" => new CsvFormatter(config.outputSeparator)
        case "md"  => new MarkdownFormatter()
        case _ => throw new IllegalArgumentException(s"Unknown format: ${config.outputFormat}")
      }
      val outputText = formatter.format(finalTable, config.showHeaders)

      val outputDestination = config.outputFile match {
        case Some(path) => new FileOutput(path)
        case None => new ConsoleOutput()
      }
      outputDestination.write(outputText)
      println("Done!")

    } catch {
      case e: IllegalArgumentException =>
        System.err.println(s"Configuration Error: ${e.getMessage}")
        println("\n--- Help ---")
        ArgsParser.printHelp()
        System.exit(1)
      case e: Exception =>
        System.err.println(s"Error: ${e.getMessage}")
        e.printStackTrace()
        System.exit(1)
    }
  }
}