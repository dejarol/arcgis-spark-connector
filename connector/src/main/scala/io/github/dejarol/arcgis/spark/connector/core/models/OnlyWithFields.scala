package io.github.dejarol.arcgis.spark.connector.core.models

trait OnlyWithFields[T] {

  /**
   * TODO
   * @param names
   * @return
   */
  def onlyWithFields(names: Seq[String]): OnlyWithFields[T]
}
