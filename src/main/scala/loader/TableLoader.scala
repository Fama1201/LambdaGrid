package loader

import model.Table
import scala.io.Source


trait InputSource {
  def readLines(): Seq[String]
}


case class FileSource(path: String) extends InputSource {
  override def readLines(): Seq[String] = Source.fromFile(path).getLines().toSeq
}


trait TableFormat {
  def parse(lines: Seq[String]): Table
}


trait TableLoader {
  def load(source: InputSource): Table
}


class GenericTableLoader(format: TableFormat) extends TableLoader {
  override def load(source: InputSource): Table = format.parse(source.readLines())
}