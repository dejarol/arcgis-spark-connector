package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.{BuilderOf, IllegalGeometryColumnException}
import io.github.dejarol.arcgis.spark.connector.core.schema.StructTypeExtension
import org.apache.spark.sql.catalyst.InternalRow
import org.apache.spark.sql.types.StructType
import org.json4s.JsonAST.JDouble
import org.json4s.{JField, JInt, JObject}

/**
 * Decodes an embedded point geometry column from a Spark internal row into JSON.
 *
 * @param geometryColumnOrdinal ordinal of the geometry column in the row
 * @param xOrdinal              ordinal of `x` inside the geometry struct
 * @param yOrdinal              ordinal of `y` inside the geometry struct
 * @param srOrdinal             ordinal of `spatialReference` inside the geometry struct
 * @param wkidOrdinal           ordinal of `wkid` inside the spatial-reference struct
 * @param latestWKIDOrdinal     optional ordinal of `latestWkid` inside the spatial-reference struct
 * @since 0.4.0
 */
case class EmbeddedPointGeometryColumnDecoder(
                                               geometryColumnOrdinal: Int,
                                               xOrdinal: Int,
                                               yOrdinal: Int,
                                               srOrdinal: Int,
                                               wkidOrdinal: Int,
                                               latestWKIDOrdinal: Option[Int]
                                             )
  extends GeometryDecoder {

  /**
   * Converts the geometry column of a Spark row into an ArcGIS point JSON object.
   *
   * @param row Spark internal row to decode
   * @return a JSON object with `x`, `y`, and `spatialReference`
   * @since 0.4.0
   */
  override def decode(row: InternalRow): JObject = {

    // [1] Convert the geometry column into an Internal row
    val geometryRow = row.getStruct(geometryColumnOrdinal, 3)

    // [2] Extract y and y
    val x = JField("x", JDouble(geometryRow.getDouble(xOrdinal)))
    val y = JField("y", JDouble(geometryRow.getDouble(yOrdinal)))

    // [3] Extract spatialReference:
    // if latestWKid ordinal is defined, 'spatialReference' has 2 fields: wkid and latestWKid.
    // As a consequence, the output JSON object will have 2 fields. Otherwise, only 1 (wkid)
    val srNumFields = latestWKIDOrdinal.map(_ => 2).getOrElse(1)
    val srRow = geometryRow.getStruct(srOrdinal, srNumFields)
    val srWKIDField = getSRInnerField(srRow, "wkid", wkidOrdinal)
    val srInnerFields: Seq[JField] = latestWKIDOrdinal.map {
      ordinal =>
        Seq(
          srWKIDField,
          getSRInnerField(srRow, "latestWkid", ordinal)
        )
    }.getOrElse(
      Seq(srWKIDField)
    )

    // [4] Create final JObject
    val sr = JField("spatialReference", JObject(srInnerFields: _*))
    JObject(Seq(x, y, sr): _*)
  }

  /**
   * Reads a spatial-reference integer field from a nested row.
   *
   * @param srRow   nested spatial-reference row
   * @param name    field name written into the JSON object
   * @param ordinal ordinal of the integer field in `srRow`
   * @return a JSON field with the given name and integer value
   * @since 0.4.0
   */
  private def getSRInnerField(
                               srRow: InternalRow,
                               name: String,
                               ordinal: Int
                             ): JField = {

    JField(
      name,
      JInt(srRow.getInt(ordinal))
    )
  }
}

object EmbeddedPointGeometryColumnDecoder {

  /**
   * Creates a builder for a decoder that reads an embedded point geometry column.
   *
   * @param schema    Spark schema that contains the geometry column
   * @param fieldName name of the geometry column
   * @return a builder that validates `fieldName` and creates the decoder
   * @since 0.4.0
   */
  def builder(
               schema: StructType,
               fieldName: String
             ): BuilderOf[GeometryDecoder] = {

    //noinspection ConvertExpressionToSAM
    new BuilderOf[GeometryDecoder] {

      /**
       * Validates the geometry column and creates the decoder.
       *
       * @return a decoder bound to the geometry column
       * @throws IllegalGeometryColumnException if the field is not a struct with `x`, `y`, and `spatialReference`
       * @since 0.4.0
       */
      override def build(): GeometryDecoder = {

        import StructTypeExtension._

        // [1] If it's a struct, proceed in the evaluation
        schema(fieldName).dataType match {

          // [1.1] Does the field define both 'x', 'y' and 'spatialReference' ?
          case s: StructType if
            s.containsBothXAndYCoordinates() &
              s.containsSpatialReference() =>

            val spatialReferenceStructSchema = s.unsafeSpatialReferenceSchema()
            EmbeddedPointGeometryColumnDecoder(
              schema.unsafeIndexOfField(fieldName),
              s.unsafeIndexOfField("x"),
              s.unsafeIndexOfField("y"),
              s.unsafeIndexOfField("spatialReference"),
              spatialReferenceStructSchema.unsafeIndexOfField("wkid"),
              spatialReferenceStructSchema.latestWKIDOrdinal()
            )
            // If not a struct, throw an appropriate exception
          case _ => throw IllegalGeometryColumnException.forNonEligiblePointGeometryColumn(fieldName)
        }
      }
    }
  }
}
