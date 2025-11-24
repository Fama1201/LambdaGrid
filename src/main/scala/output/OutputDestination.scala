package output

import java.io.{File, PrintWriter}

/**
 * Contrato para cualquier destino de salida.
 */
trait OutputDestination {
  /**
   * Escribe el contenido en el destino.
   * @param content El texto final ya formateado.
   */
  def write(content: String): Unit
}

/**
 * Opción 1: Escribir en la consola (Standard Output).
 */
class ConsoleOutput extends OutputDestination {
  def write(content: String): Unit = {
    println(content)
  }
}

/**
 * Opción 2: Escribir en un archivo.
 */
class FileOutput(path: String) extends OutputDestination {
  def write(content: String): Unit = {
    // Usamos PrintWriter de Java (es la forma estándar y fácil)
    val file = new File(path)
    val writer = new PrintWriter(file)

    try {
      writer.write(content)
    } finally {
      // Bloque 'finally' para asegurar que cerramos el archivo
      // incluso si hay un error al escribir.
      writer.close()
    }
  }
}