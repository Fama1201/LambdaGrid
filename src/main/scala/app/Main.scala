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
      // Convertimos el array de strings en nuestro objeto de configuración (AppConfig)
      val config = ArgsParser.parse(args)

      // --- AYUDA: Si el usuario pidió ayuda, la mostramos y salimos ---
      if (config.showHelp) {
        ArgsParser.printHelp()
        System.exit(0)
      }

      // 2. Cargar Tabla
      // Usamos el loader con el separador que el usuario eligió (o coma por defecto)
      println(s"Loading file: ${config.inputFile}...")
      val loader = new CsvLoader(config.inputSeparator)
      val rawTable = loader.load(config.inputFile)

      // 3. Evaluar Fórmulas
      // Este es el proceso de transformar texto (=A1+5) en números reales.
      println("Evaluating formulas...")
      val parser = new FormulaParser()
      val evaluator = new FormulaEvaluator(parser)

      // Recorremos el mapa de celdas original.
      // Si es una fórmula, la evaluamos. Si no, la dejamos igual.
      val evaluatedCells = rawTable.cells.map { case (coord, cell) =>
        cell match {
          case f: FormulaCell =>
            // A. Convertimos texto a AST
            val ast = parser.parse(f.content)
            // B. Evaluamos el AST (con recursión y detección de ciclos)
            val resultValue = evaluator.evaluate(ast, rawTable)
            // C. Reemplazamos la FormulaCell con una NumberCell
            (coord, NumberCell(resultValue))

          case other =>
            // Si es NumberCell o EmptyCell, pasa directo
            (coord, other)
        }
      }
      // Creamos la nueva tabla con los valores ya calculados
      val evaluatedTable = Table(evaluatedCells)

      // 4. Filtrar
      // Aplicamos la lista de filtros (si hay alguno)
      println("Applying filters...")
      val filterer = new TableFilterer()
      val filteredTable = filterer.apply(evaluatedTable, config.filters)

      // 5. Recortar Rango (Slicing)
      // Si el usuario definió un rango (--range A1 C3), recortamos la tabla.
      val finalTable = config.range match {
        case Some((from, to)) =>
          println(s"Slicing range ${from} to ${to}...")
          new TableSlicer().slice(filteredTable, from, to)
        case None => filteredTable
      }

      // 6. Formatear
      // Convertimos la tabla final a texto (CSV o Markdown)
      val formatter = config.outputFormat match {
        case "csv" => new CsvFormatter(config.outputSeparator)
        case "md"  => new MarkdownFormatter()
        case _ => throw new IllegalArgumentException(s"Unknown format: ${config.outputFormat}")
      }
      val outputText = formatter.format(finalTable)

      // 7. Salida (Output)
      // Escribimos el resultado en consola o archivo
      val outputDestination = config.outputFile match {
        case Some(path) => new FileOutput(path)
        case None => new ConsoleOutput()
      }

      outputDestination.write(outputText)
      println("Done!")

    } catch {
      // Error de configuración (Usuario escribió mal un argumento)
      case e: IllegalArgumentException =>
        System.err.println(s"Configuration Error: ${e.getMessage}")
        println("\n--- Help ---")
        ArgsParser.printHelp() // Le mostramos cómo usar el programa
        System.exit(1)

      // Cualquier otro error inesperado (Archivo no encontrado, ciclo infinito, etc.)
      case e: Exception =>
        System.err.println(s"Error: ${e.getMessage}")
        e.printStackTrace() // Útil para debugging
        System.exit(1)
    }
  }
}