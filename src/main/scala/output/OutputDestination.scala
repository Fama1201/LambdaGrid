package output

import java.io.{File, PrintWriter}

/**
 * The contract (interface) for where the data goes.
 * It just says: "I promise to write this string somewhere."
 */
trait OutputDestination {
  def write(content: String): Unit
}

/**
 * Option 1: The screen (Console).
 * Good for quick checks or piping to other commands.
 */
class ConsoleOutput extends OutputDestination {
  def write(content: String): Unit = {
    println(content)
  }
}

/**
 * Option 2: A real file on the disk.
 * Good for saving your work.
 */
class FileOutput(path: String) extends OutputDestination {
  def write(content: String): Unit = {
    // We use Java's standard PrintWriter. It's old but reliable.
    val file = new File(path)
    val writer = new PrintWriter(file)

    try {
      writer.write(content)
    } finally {
      // Vital: Always close the file!
      // The 'finally' block runs even if writing fails, so we don't lock the file forever.
      writer.close()
    }
  }
}