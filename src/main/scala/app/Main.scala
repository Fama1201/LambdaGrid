package app

import loader.{CsvLoader, GenericTableLoader}
import parser.FormulaParser
import evaluator.FormulaEvaluator
import filter.TableFilterer
import tool.TableSlicer
import output.{CsvFormatter, MarkdownFormatter, ConsoleOutput, FileOutput}

object Main {
  def main(args: Array[String]): Unit = {
    try {
      val config = ArgsParser.parse(args)
      if (config.showHelp) { ArgsParser.printHelp(); System.exit(0) }

   
      val tableFormat = new CsvLoader(config.inputSeparator)
      val loader = new GenericTableLoader(tableFormat)

      val parser = new FormulaParser()
      val evaluator = new FormulaEvaluator(parser)
      val filterer = new TableFilterer()
      val slicer = new TableSlicer()

      val app = new TableApp(loader, parser, evaluator, filterer, slicer)


      val formatter = config.outputFormat match {
        case "csv" => new CsvFormatter(config.outputSeparator)
        case "md"  => new MarkdownFormatter()
        case other => throw new IllegalArgumentException(s"Unknown format: $other")
      }

   
      val destination = config.outputFile match {
        case Some(path) => new FileOutput(path)
        case None       => new ConsoleOutput()
      }

      app.run(
        inputPath = config.inputFile,
        filters = config.filters,
        range = config.range,
        formatter = formatter,
        destination = destination,
        showHeaders = config.showHeaders
      )

    } catch {
      case e: Exception =>
        System.err.println(s"Error: ${e.getMessage}")
        e.printStackTrace()
        System.exit(1)
    }
  }
}