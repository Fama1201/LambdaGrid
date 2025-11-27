package output

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import java.io.File
import scala.io.Source

class OutputSuite extends AnyFunSuite with Matchers {

  test("FileOutput should write content to a file") {
    // 1. Arrange
    val tempFile = File.createTempFile("test-output", ".txt")
    val path = tempFile.getAbsolutePath
    val content = "Hola Mundo\nEsto es una prueba"

    val fileOutput = new FileOutput(path)

    // 2. Act
    fileOutput.write(content)

    // 3. Assert
    // Leemos el archivo real para ver si tiene lo que escribimos
    val fileSource = Source.fromFile(path)
    val readContent = fileSource.mkString
    fileSource.close() // ¡Importante cerrar!

    readContent shouldBe content

    // Limpieza (borrar el archivo temporal)
    tempFile.delete()
  }
}