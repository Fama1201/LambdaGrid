package app

import filter.RowFilter
import model.Coordinate

case class AppConfig(
                      inputFile: String = "",
                      inputSeparator: Char = ',',
                      filters: Seq[RowFilter] = Seq.empty,
                      range: Option[(Coordinate, Coordinate)] = None,
                      outputFile: Option[String] = None,
                      outputFormat: String = "csv",
                      outputSeparator: Char = ',',
                      showHeaders: Boolean = false,
                      // NUEVO CAMPO:
                      showHelp: Boolean = false
                    )