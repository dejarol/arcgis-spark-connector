package io.github.dejarol.arcgis.spark.connector.write.decoding

import org.json4s.JValue

/**
 * TODO
 */
trait SparkInternalValueDecoder
  extends Serializable {

  /** TODO
   * @param value
   * @return
   */
  def decode(value: Object): JValue

}
