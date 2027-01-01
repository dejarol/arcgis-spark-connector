package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.{BuilderOf, IllegalGeometryColumnException}
import io.github.dejarol.arcgis.spark.connector.core.schema.StructTypeExtension
import org.apache.spark.sql.catalyst.InternalRow
import org.apache.spark.sql.types.StructType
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

object XYPointGeometryDecoder {

  /**
   * Creates a builder for a decoder that reads point coordinates from two columns.
   *
   * @param schema   Spark schema that contains the coordinate columns
   * @param xColName name of the x-coordinate column
   * @param yColName name of the y-coordinate column
   * @param wkid     well-known ID written into `spatialReference`
   * @return a builder that validates the coordinate columns and creates the decoder
   * @since 0.4.0
   */
  def builder(
               schema: StructType,
               xColName: String,
               yColName: String,
               wkid: Int
             ): BuilderOf[GeometryDecoder] = {

    import StructTypeExtension._

    //noinspection ConvertExpressionToSAM
    new BuilderOf[GeometryDecoder] {

      /**
       * Validates the coordinate columns and creates the decoder.
       *
       * @return a decoder bound to the `x` and `y` columns
       * @throws IllegalGeometryColumnException if either column is missing or is not a double
       * @since 0.4.0
       */
      override def build(): GeometryDecoder = {

        val xIsValid = schema.existsCoordinateFieldWithName(xColName)
        val yIsValid = schema.existsCoordinateFieldWithName(yColName)
        if (xIsValid & yIsValid) {
          XYPointGeometryDecoder(
            schema.unsafeIndexOfField(xColName),
            schema.unsafeIndexOfField(yColName),
            wkid
          )
        } else {
          val invalidColumn = if (!xIsValid) xColName else yColName
          throw IllegalGeometryColumnException.forNonEligibleXYColumn(invalidColumn)
        }
      }
    }
  }
}
