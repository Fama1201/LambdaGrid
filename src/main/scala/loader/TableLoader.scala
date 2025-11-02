package loader


import model.Table



trait TableLoader {





  def load(source: String ): Table
}