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
      // 1. Parsear Argumentos
      val config = ArgsParser.parse(args)

      // 2. Cargar Tabla
      println(s"Loading file: ${config.inputFile}...")
      val loader = new CsvLoader(config.inputSeparator)
      val rawTable = loader.load(config.inputFile)

      // 3. Evaluar Fórmulas (El paso crítico)
      // Tenemos que recorrer la tabla y evaluar celda por celda.
      println("Evaluating formulas...")
      val parser = new FormulaParser()
      val evaluator = new FormulaEvaluator(parser)

      // Creamos una NUEVA tabla con los valores evaluados
      // map espera tuplas (Coord, Cell), así que iteramos sobre el mapa rawTable.cells
      val evaluatedCells = rawTable.cells.map { case (coord, cell) =>
        cell match {
          case f: FormulaCell =>
            // Si es fórmula, la evaluamos
            val ast = parser.parse(f.content)
            // Evaluamos usando rawTable como referencia para buscar valores
            val resultValue = evaluator.evaluate(ast, rawTable)
            (coord, NumberCell(resultValue))

          case other =>
            (coord, other) // Si es número o vacía, se queda igual
        }
      }
      val evaluatedTable = Table(evaluatedCells)

      // 4. Filtrar
      println("Applying filters...")
      val filterer = new TableFilterer()
      val filteredTable = filterer.apply(evaluatedTable, config.filters)

      // 5. Recortar Rango (Si aplica)
      val finalTable = config.range match {
        case Some((from, to)) =>
          println(s"Slicing range ${from} to ${to}...")
          new TableSlicer().slice(filteredTable, from, to)
        case None => filteredTable
      }

      // 6. Formatear
      val formatter = config.outputFormat match {
        case "csv" => new CsvFormatter(config.outputSeparator)
        case "md"  => new MarkdownFormatter()
        case _ => throw new IllegalArgumentException(s"Unknown format: ${config.outputFormat}")
      }
      val outputText = formatter.format(finalTable)

      // 7. Salida
      val outputDestination = config.outputFile match {
        case Some(path) => new FileOutput(path)
        case None => new ConsoleOutput()
      }

      outputDestination.write(outputText)
      println("Done!")

    } catch {
      case e: Exception =>
        // Manejo global de errores para que el usuario vea qué pasó
        System.err.println(s"Error: ${e.getMessage}")
        e.printStackTrace()
        System.exit(1)
    }
  }
}