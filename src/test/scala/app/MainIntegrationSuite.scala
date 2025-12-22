package app

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import java.io.File
import java.nio.file.Files

class MainIntegrationSuite extends AnyFunSuite with Matchers {

  test("Main should run end-to-end generating an output file") {
    // 1. Crear archivos temporales
    val inputFile = File.createTempFile("test_input", ".csv")
    val outputFile = File.createTempFile("test_output", ".csv")
    inputFile.deleteOnExit()
    outputFile.deleteOnExit()

    // 2. Escribir datos de prueba
    // A1=10, B1=20
    // A2=5,  B2==A1+B1 (30)
    Files.write(inputFile.toPath, "10,20\n5,=A1+B1".getBytes)


    val args = Array(
      "--input-file", inputFile.getAbsolutePath,
      "--output-file", outputFile.getAbsolutePath,
      "--output-format", "csv",
      "--headers"
    )

    Main.main(args)

    val outputContent = scala.io.Source.fromFile(outputFile).mkString
    outputContent should include ("10,20")
    outputContent should include ("5,30") // Fórmula evaluada
  }

  test("Main should print help if --help is passed") {

  }
}