package io.github.dejarol.arcgis.spark.connector.write.decoding

import org.apache.spark.sql.catalyst.InternalRow
import org.json4s.JsonAST.JObject

/**
 * Decodes Spark row geometry into ArcGIS JSON.
 *
 * @since 0.4.0
 */
trait GeometryDecoder
  extends Serializable {

  /**
   * Converts the geometry of a Spark row into an ArcGIS JSON object.
   *
   * @param row Spark internal row to decode
   * @return the geometry as a JSON object
   * @since 0.4.0
   */
  def decode(row: InternalRow): JObject
}