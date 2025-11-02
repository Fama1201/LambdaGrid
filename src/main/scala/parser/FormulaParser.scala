package parser

import model.ast._
import model.Coordinate
// Esta es la línea corregida:
import scala.util.{Try, Success, Failure}


class FormulaParser {

  /**
   * Toma un String de fórmula (ej. "=5" o "=A1+B2")
   * y lo convierte en un árbol de objetos Expression.
   */
  def parse(formulaText: String): Expression = {
    // La fórmula siempre empieza con '='.
    // Nos saltamos ese primer carácter.
    val content = formulaText.drop(1)

    Try(content.toInt) match {
      // Ahora Scala SÍ sabe qué es "Success"
      case Success(number) => NumberLiteral(number)

      // Y también sabe qué es "Failure"
      case Failure(_) =>
        // TODO: Implementar el parseo de verdad para "A1", "A1+B2", etc.
        ???
    }
  }
}