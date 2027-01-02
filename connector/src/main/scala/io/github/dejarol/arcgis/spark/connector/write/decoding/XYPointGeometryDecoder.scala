package io.github.dejarol.arcgis.spark.connector.write.decoding

import org.apache.spark.sql.catalyst.InternalRow
import org.json4s.JsonAST.{JDouble, JInt}
import org.json4s.{JField, JObject}

/**
 * Decodes a point geometry from separate `x` and `y` columns into ArcGIS JSON.
 *
 * @param xOrdinal ordinal of the x-coordinate column in the row
 * @param yOrdinal ordinal of the y-coordinate column in the row
 * @param wkid     well-known ID written into `spatialReference`
 * @since 0.4.0
 */
case class XYPointGeometryDecoder(
                                 private val xOrdinal: Int,
                                 private val yOrdinal: Int,
                                 private val wkid: Int
                                 )
  extends GeometryDecoder {

  /**
   * Builds an ArcGIS point JSON object from the `x` and `y` columns of a Spark row.
   *
   * @param row Spark internal row to decode
   * @return a JSON object with `x`, `y`, and `spatialReference`
   * @since 0.4.0
   */
  override def decode(row: InternalRow): JObject = {

    val x: JField = JField("x", JDouble(row.getDouble(xOrdinal)))
    val y: JField = JField("y", JDouble(row.getDouble(yOrdinal)))
    val sr: JField = JField("spatialReference", JObject(JField("wkid", JInt(wkid))))
    JObject(
      Seq(x, y, sr): _*
    )
  }
}
