package loader

import model.Table

/**
 * This is the blueprint (interface) for any tool that loads a table.
 * It ensures that all loaders (whether CSV, JSON, or generic) follow the same rule.
 */
trait TableLoader {

  /**
   * The main contract:
   * "Give me a file path (source), and I promise to give you a Table object."
   */
  def load(source: String): Table
}