package output

import org.scalatest.funsuite.AnyFunSuite
import org.scalatest.matchers.should.Matchers
import java.io.{File, FileNotFoundException}
import scala.io.Source

class OutputSuite extends AnyFunSuite with Matchers {

  // --- Success Scenarios ---

  test("FileOutput should successfully write content to a temporary file") {
    // 1. Arrange
    val tempFile = File.createTempFile("test-output", ".txt")
    val path = tempFile.getAbsolutePath
    val content = "Hello World\nTesting Output"

    val fileOutput = new FileOutput(path)

    // 2. Act
    fileOutput.write(content)

    // 3. Assert
    // Verify file content matches input
    val fileSource = Source.fromFile(path)
    val readContent = fileSource.mkString
    fileSource.close() // Clean up resource

    readContent shouldBe content

    // Cleanup
    tempFile.delete()
  }

  test("FileOutput should overwrite existing file content (not append)") {
    // 1. Arrange
    val tempFile = File.createTempFile("test-overwrite", ".txt")
    val path = tempFile.getAbsolutePath
    val fileOutput = new FileOutput(path)

    // Pre-write something
    fileOutput.write("Old Content")

    // 2. Act
    fileOutput.write("New Content")

    // 3. Assert
    val fileSource = Source.fromFile(path)
    val readContent = fileSource.mkString
    fileSource.close()

    readContent shouldBe "New Content" // Should not contain "Old Content"
    tempFile.delete()
  }

  // --- Failure Scenarios (Edge Cases) ---

  test("FileOutput should throw exception if path points to an existing directory") {
    // Trying to write to a directory path usually throws FileNotFoundException (Access Denied) in Java
    val tempDir = java.nio.file.Files.createTempDirectory("test-dir").toFile
    val path = tempDir.getAbsolutePath
    val fileOutput = new FileOutput(path)

    assertThrows[FileNotFoundException] {
      fileOutput.write("Should fail")
    }

    tempDir.delete()
  }

  test("FileOutput should throw exception if parent directory does not exist") {
    // Trying to write to /tmp/nonexistent_folder/file.txt without creating the folder first
    val invalidPath = System.getProperty("java.io.tmpdir") + "/non_existent_folder_xyz/output.txt"
    val fileOutput = new FileOutput(invalidPath)

    // Java's PrintWriter throws FileNotFoundException if it can't create the file
    assertThrows[FileNotFoundException] {
      fileOutput.write("Should fail")
    }
  }

  // Optional: ConsoleOutput test (Just ensuring it doesn't crash)
  test("ConsoleOutput should run without exception") {
    // We can't easily assert stdout without complex mocking,
    // but we can ensure calling write doesn't throw.
    val console = new ConsoleOutput()
    noException should be thrownBy console.write("Test Console Output")
  }
}