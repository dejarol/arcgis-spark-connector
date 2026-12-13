package io.github.dejarol.arcgis.spark.connector.core.models

/**
 * A value whose fields can be restricted by name.
 *
 * @tparam T type associated with the field selection
 * @since 0.4.0
 */
trait OnlyWithFields[T] {

  /**
   * Selects fields by name.
   *
   * @param names field names to retain
   * @return the value restricted to the selected fields
   * @since 0.4.0
   */
  def onlyWithFields(names: Seq[String]): OnlyWithFields[T]
}
