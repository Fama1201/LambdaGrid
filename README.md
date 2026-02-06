# Table Processor 📊

A **Command Line Interface (CLI) spreadsheet processor** written in **Scala 3**.

This project implements a fully-featured table processing engine capable of **formula evaluation, filtering, slicing, and CSV transformation**, designed under **strict Object-Oriented Programming (OOP)** and **immutability principles**.

No external libraries are used for the core business logic.

---

## 🚀 Key Features

### 📥 Data Loading
- Supports CSV input files
- Custom input separators: `,`, `;`, `|`, etc.

### 🧮 Formula Evaluation
- Basic arithmetic operations: `+`, `-`, `*`, `/`
- Cell references (e.g. `=A1+B2`)
- Recursive evaluation of dependency chains
- Cycle detection to prevent infinite loops
- Controlled error handling for invalid formulas

### 🔍 Powerful Filtering
- Numeric comparisons (`>`, `<`, `>=`, `<=`, `==`)
- Empty and non-empty cell detection
- Multiple filters can be combined

### ✂️ Table Manipulation
- Extract rectangular ranges using Excel-style coordinates

### 📤 Flexible Output
- Output formats: CSV, Markdown
- Output destinations: Console or File

### 🖥️ Robust CLI Interface
- Flexible arguments
- Auto-generated help page
- Strong validation and error messages

---

## 🏗️ Architecture & Design

The project follows a modular architecture with strict separation of concerns and immutable data structures.

---

## 🛠️ Build & Run

### Run Tests
```bash
sbt test
```

### Run Application
```bash
sbt "run --input-file <file> [options]"
```

---

## 📂 Project Structure

The project is organized following a clear separation of concerns. Each package has a single responsibility.

```text
src/main/scala/
├── app/
│   ├── Main.scala              # Entry point and orchestration
│   ├── AppConfig.scala         # CLI configuration model
│   └── ArgsParser.scala        # Recursive argument parser
├── model/
│   ├── Table.scala             # Immutable table structure
│   ├── Cell.scala              # Cell ADTs
│   ├── Coordinate.scala        # Coordinate logic
│   └── ast/
│       ├── Expression.scala    # Base AST trait
│       ├── NumberLiteral.scala # Numeric literal node
│       ├── CellReference.scala # Cell reference node
│       └── BinaryOperation.scala # Arithmetic operation node
├── loader/
│   ├── TableLoader.scala       # Loader abstraction
│   └── CsvLoader.scala         # CSV implementation
├── parser/
│   └── FormulaParser.scala     # Formula → AST converter
├── evaluator/
│   └── FormulaEvaluator.scala  # Recursive evaluator
├── filter/
│   ├── RowFilter.scala         # Filter strategies
│   └── TableFilterer.scala     # Filter applicator
├── tool/
│   └── TableSlicer.scala       # Range slicing utility
└── output/
    ├── TableFormatter.scala    # CSV & Markdown formatters
    └── OutputDestination.scala # File & Console writers
```

---

## 📌 Project Status

Actively developed academic-grade project showcasing clean Scala 3 design, strong OOP principles, and immutable data structures.
