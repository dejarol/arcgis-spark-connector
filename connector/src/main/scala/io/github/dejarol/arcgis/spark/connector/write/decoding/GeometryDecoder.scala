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

/**
 * Builds a [[GeometryDecoder]] after validating the write schema.
 *
 * @since 0.4.0
 */
trait GeometryDecoderBuilder {

  /**
   * Creates a geometry decoder for the configured schema.
   *
   * @return a decoder ready to convert Spark rows
   * @since 0.4.0
   */
  def build(): GeometryDecoder
}
