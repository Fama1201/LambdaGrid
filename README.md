Table Processor 📊
A Command Line Interface (CLI) spreadsheet processor written in Scala 3.

This project implements an engine for formula evaluation, filtering, and CSV table transformation, designed under strict Object-Oriented Programming (OOP) and Immutability principles.

🚀 Key Features
Data Loading: Supports CSV files with custom separators (,, ;, |, etc.).

Formula Evaluator:

Supports basic math operations (+, -, *, /).

Supports cell references (e.g., =A1+B2).

Recursive Evaluation: Resolves dependency chains (A1 depends on B1, which depends on C1).

Cycle Detection: Detects and prevents infinite loops (e.g., A1 depends on A1) by raising controlled errors.

Powerful Filters:

Numeric comparison (> 10, <= 5, == 0, etc.).

Empty cell detection (--filter-is-empty).

Table Manipulation: Extracts specific ranges (Slicing) using coordinates (e.g., A1 to C3).

Flexible Output:

Formats: CSV or Markdown (with support for pretty-printed tables).

Destinations: Console (stdout) or File.

Robust CLI Interface: Flexible arguments, auto-generated help page, and error validation.

🏗️ Architecture and OOP Design
The project follows a modular architecture based on Separation of Concerns. No external libraries are used for the core business logic.

1. Data Model (model)
   Immutability: The main Table class is immutable. Any operation (putCell, filter) returns a new instance of the table, ensuring thread safety and data integrity.

Algebraic Data Types (ADTs):

sealed trait Cell: Defines NumberCell, FormulaCell, and EmptyCell.

case class Coordinate: Handles conversion between zero-based indices (0,0) and Excel notation "A1".

2. Evaluation (parser & evaluator)
   AST (Abstract Syntax Tree): Formulas are parsed into an object tree (Expression), implementing the Composite Pattern.

Nodes: NumberLiteral, CellReference, BinaryOperation.

Recursive Descent: The FormulaEvaluator traverses the tree recursively.

Cycle Detection: Maintains a Set of visited coordinates during recursion to detect circular references.

3. Transformation (filter & tool)
   Strategy Pattern: Filtering uses the RowFilter trait to define different strategies:

ValueFilter: Strategy for numeric comparisons.

EmptyFilter / NonEmptyFilter: State-based strategies.

TableFilterer: Applies a list of filters using functional logic (forall) to decide which rows to keep.

4. Input/Output (loader & output)
   Abstraction: Uses TableLoader, TableFormatter, and OutputDestination traits to decouple logic from specific implementations (CSV vs Markdown, File vs Console).

🛠️ Build and Run
The project uses sbt.

Run Tests (100% Coverage)

Bash

sbt test
Run the Application The general syntax is:

Bash

sbt "run --input-file <file> [options]"
📖 Usage Examples
1. View Help

Bash

sbt "run --help"
2. Load, Evaluate, and Show in Markdown Reads a CSV, calculates all formulas, and displays the result in a pretty-printed Markdown table with headers.

Bash

sbt "run --input-file data.csv --output-format md --headers --stdout"
3. Filter Data and Save to File Loads data.csv, filters rows where column B is greater than 100, and saves the result to result.csv.

Bash

sbt "run --input-file data.csv --filter B > 100 --output-file result.csv"
4. Complex Operations (Slicing and Custom Format) Loads a semicolon-separated file, slices the range from A1 to C5, and outputs it in CSV format separated by pipes (|).

Bash

sbt "run --input-file raw.txt --input-separator ';' --range A1 C5 --output-separator '|' --stdout"
📂 Project Structure
src/main/scala/
├── app/
│   ├── Main.scala           # Entry point and orchestration
│   ├── AppConfig.scala      # CLI configuration model
│   └── ArgsParser.scala     # Recursive argument parser
├── model/
│   ├── Table.scala          # Main data structure (Map)
│   ├── Cell.scala           # Cell type definitions
│   ├── Coordinate.scala     # Coordinate logic
│   └── ast/                 # Abstract Syntax Tree for formulas
├── loader/
│   ├── TableLoader.scala    # Loading interface
│   └── CsvLoader.scala      # CSV implementation
├── parser/
│   ├── FormulaParser.scala  # String -> Expression (AST) converter
├── evaluator/
│   ├── FormulaEvaluator.scala # Math logic and recursion
├── filter/
│   ├── RowFilter.scala      # Filtering strategies
│   └── TableFilterer.scala  # Filter applicator
├── tool/
│   └── TableSlicer.scala    # Range slicing tool
└── output/
├── TableFormatter.scala # CSV and Markdown formatters
└── OutputDestination.scala # File and Console writers