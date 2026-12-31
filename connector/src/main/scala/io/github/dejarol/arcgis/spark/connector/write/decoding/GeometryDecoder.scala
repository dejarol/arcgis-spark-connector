package io.github.dejarol.arcgis.spark.connector.write.decoding

import org.apache.spark.sql.catalyst.InternalRow
import org.json4s.JsonAST.JObject

/**
 * TODO
 */
trait GeometryDecoder
  extends Serializable {

  def decode(row: InternalRow): JObject
}

/**
 * TODO
 */
trait GeometryDecoderBuilder {

  def build(): GeometryDecoder
}