package model.ast

import model.Coordinate

sealed trait Expression

case class NumberLiteral(value: Int) extends Expression
case class CellReference(coord: Coordinate) extends Expression

/**
 * ¡NUEVO!
 * Representa una operación matemática de dos partes (binaria).
 * * Concepto de Scala: RECURSIVIDAD EN DATOS 🔄
 * Fíjate que 'left' y 'right' son de tipo 'Expression'.
 * Esto significa que pueden contener OTROS BinaryOperation dentro.
 * Así es como se forman los árboles infinitos.
 */
case class BinaryOperation(op: String, left: Expression, right: Expression) extends Expression