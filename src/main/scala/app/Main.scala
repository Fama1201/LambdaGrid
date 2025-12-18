package app

import loader.CsvLoader
import parser.FormulaParser
import evaluator.FormulaEvaluator
import filter.TableFilterer
import tool.TableSlicer
import output.{CsvFormatter, MarkdownFormatter, ConsoleOutput, FileOutput}
import model.{Table, NumberCell, FormulaCell}

object Main {
  def main(args: Array[String]): Unit = {
    try {
      // 1. Parse CLI arguments using our custom recursive parser
      val config = ArgsParser.parse(args)

      // If user asked for help, print it and exit nicely.
      if (config.showHelp) {
        ArgsParser.printHelp()
        System.exit(0)
      }

      println(s"Loading file: ${config.inputFile}...")

      // 2. Load the raw data from CSV
      // We assume the file exists (checked by ArgsParser logic or Loader exception)
      val loader = new CsvLoader(config.inputSeparator)
      val rawTable = loader.load(config.inputFile)

      println("Evaluating formulas...")

      // 3. Setup the Formula Engine
      // Extensibility Tip: We define operators here, not inside the parser/evaluator.
      // If we need '%' later, we just add it here.
      val supportedOperators = Set('+', '-', '*', '/')

      val operationsMap: Map[String, (Int, Int) => Int] = Map(
        "+" -> ((a, b) => a + b),
        "-" -> ((a, b) => a - b),
        "*" -> ((a, b) => a * b),
        // Safety check for division by zero
        "/" -> ((a, b) => if (b == 0) throw new ArithmeticException("Division by zero") else a / b)
      )

      // Inject dependencies: Parser knows symbols, Evaluator knows logic.
      val parser = new FormulaParser(supportedOperators)
      val evaluator = new FormulaEvaluator(parser, operationsMap)

      // 4. Evaluate all cells
      // We map over the table. If it's a formula, we resolve it.
      val evaluatedCells = rawTable.cells.map { case (coord, cell) =>
        cell match {
          case f: FormulaCell =>
            try {
              val ast = parser.parse(f.content)
              // Recursively evaluate the AST
              val resultCell = evaluator.evaluate(ast, rawTable)
              (coord, resultCell)
            } catch {
              // Graceful error handling: show <ERROR> instead of crashing app
              case _: Exception => (coord, FormulaCell("<ERROR>"))
            }
          case other => (coord, other)
        }
      }
      // Rebuild the immutable table with new values
      val evaluatedTable = Table(evaluatedCells)

      println("Applying filters...")

      // 5. Apply Filters (Strategy Pattern)
      // The filterer takes a sequence of RowFilters from config
      val filterer = new TableFilterer()
      val filteredTable = filterer.apply(evaluatedTable, config.filters)

      // 6. Slice the table if a range is specified
      val finalTable = config.range match {
        case Some((from, to)) =>
          println(s"Slicing range ${from} to ${to}...")
          new TableSlicer().slice(filteredTable, from, to)
        case None => filteredTable
      }

      // 7. Format Output
      // Choose between CSV or Markdown based on user input
      val formatter = config.outputFormat match {
        case "csv" => new CsvFormatter(config.outputSeparator)
        case "md"  => new MarkdownFormatter()
        case _ => throw new IllegalArgumentException(s"Unknown format: ${config.outputFormat}")
      }
      val outputText = formatter.format(finalTable, config.showHeaders)

      // 8. Write Result
      // To file or stdout (console)
      val outputDestination = config.outputFile match {
        case Some(path) => new FileOutput(path)
        case None => new ConsoleOutput()
      }
      outputDestination.write(outputText)
      println("Done!")

    } catch {
      // Handle known config errors (like missing input file)
      case e: IllegalArgumentException =>
        System.err.println(s"Configuration Error: ${e.getMessage}")
        ArgsParser.printHelp()
        System.exit(1)

      // Catch-all for unexpected crashes
      case e: Exception =>
        System.err.println(s"Error: ${e.getMessage}")
        e.printStackTrace()
        System.exit(1)
    }
  }
}