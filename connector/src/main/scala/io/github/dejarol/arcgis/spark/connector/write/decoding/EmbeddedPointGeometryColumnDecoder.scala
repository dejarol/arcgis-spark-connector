package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.schema.StructTypeExtension
import org.apache.spark.sql.catalyst.InternalRow
import org.apache.spark.sql.types.StructType
import org.json4s.JsonAST.JDouble
import org.json4s.{JField, JInt, JObject}

/**
 * Decodes an embedded point geometry column from a Spark internal row into JSON.
 *
 * @param geometryColumnOrdinal ordinal of the geometry column in the row
 * @param geometryColumnStruct  schema of the geometry column
 * @since 0.4.0
 */
case class EmbeddedPointGeometryColumnDecoder(
                                       private val geometryColumnOrdinal: Int,
                                       private val geometryColumnStruct: StructType
                                     )
  extends GeometryDecoder {

  import StructTypeExtension._

  /**
   * Converts the geometry column of a Spark row into an ArcGIS point JSON object.
   *
   * @param row Spark internal row to decode
   * @return a JSON object with `x`, `y`, and `spatialReference`
   * @since 0.4.0
   */
  override def decode(row: InternalRow): JObject = {

    // [1] Convert the geometry column into an Internal row
    val geometryRow = row.get(geometryColumnOrdinal, geometryColumnStruct).asInstanceOf[InternalRow]

    // [2] Extract y and y
    val x = JField("x", JDouble(geometryRow.getDouble(geometryColumnStruct.unsafeIndexOfField("x"))))
    val y = JField("y", JDouble(geometryRow.getDouble(geometryColumnStruct.unsafeIndexOfField("y"))))

    // [3] Extract spatialReference
    val srRowSchema = geometryColumnStruct.unsafeSpatialReferenceSchema()
    val srNumFields = if (srRowSchema.containsLatestWKID()) 2 else 1
    val srRow = geometryRow.getStruct(geometryColumnStruct.unsafeIndexOfField("spatialReference"), srNumFields)
    val srWKIDField = getSRInnerField(srRow, srRowSchema, "wkid")
    val srInnerFields: Seq[JField] = if (srRowSchema.containsLatestWKID()) {
      Seq(srWKIDField, getSRInnerField(srRow, srRowSchema, "latestWkid"))
    } else {
      Seq(srWKIDField)
    }

    // [4] Create final JObject
    val sr = JField("spatialReference", JObject(srInnerFields: _*))
    JObject(Seq(x, y, sr): _*)
  }

  /**
   * Reads a spatial-reference integer field from a nested row.
   *
   * @param srRow       nested spatial-reference row
   * @param srRowSchema schema of the spatial-reference row
   * @param name        field name to extract
   * @return a JSON field with the integer value
   * @since 0.4.0
   */
  private def getSRInnerField(
                               srRow: InternalRow,
                               srRowSchema: StructType,
                               name: String,
                             ): JField = {

    JField(
      name,
      JInt(
        srRow.getInt(
          srRowSchema.unsafeIndexOfField(name)
        )
      )
    )
  }
}