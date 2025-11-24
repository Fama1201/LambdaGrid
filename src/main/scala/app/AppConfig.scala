package app

import filter.RowFilter
import model.Coordinate

/**
 * Esta clase guarda el estado de la configuración de la aplicación.
 * Es inmutable. Cada vez que parseamos un argumento, creamos una copia nueva.
 */
case class AppConfig(
                      // Entrada
                      inputFile: String = "",
                      inputSeparator: Char = ',',

                      // Transformaciones
                      filters: Seq[RowFilter] = Seq.empty,
                      range: Option[(Coordinate, Coordinate)] = None,

                      // Salida
                      outputFile: Option[String] = None, // None significa Console
                      outputFormat: String = "csv",      // "csv" o "md"
                      outputSeparator: Char = ',',
                      showHeaders: Boolean = false
                    )