package model

// This is the base type for any cell in our table.
// 'sealed' means we know exactly what types of cells exist (Number, Formula, or Empty).
// No one else can invent a new cell type outside this file.
sealed trait Cell

// Represents a cell that contains a simple integer number (e.g., 42).
case class NumberCell(value: Int) extends Cell

// Represents a cell with a formula (e.g., "=A1+5").
// We store the raw string content here.
case class FormulaCell(content: String) extends Cell

// Represents a cell with nothing in it.
// It's an 'object' because all empty cells are identical, so we don't need to create new instances.
case object EmptyCell extends Cell