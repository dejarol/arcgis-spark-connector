package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.BuilderOf
import io.github.dejarol.arcgis.spark.connector.core.schema.StructTypeExtension
import org.apache.spark.sql.types.{StructField, StructType}

/**
 * TODO
 * @param schema
 * @param fieldName
 */
case class EmbeddedPointGeometryColumnDecoderBuilder(
                                                      private val schema: StructType,
                                                      private val fieldName: String)
  extends BuilderOf[GeometryDecoder] {

  import StructTypeExtension._

  override def build(): GeometryDecoder = {

    schema.safeIndexOfField(fieldName) match {
      case Some(value) => buildPointDecoderForField(schema(value))
      case None => throw new InternalRowDecoderBuilderException(
        InternalRowDecoderErrorCode.forNonExistingGeometryColumn(
          fieldName
        )
      )
    }
  }

  private def buildPointDecoderForField(field: StructField): GeometryDecoder = {

    field.dataType match {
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
      case _ => throw new InternalRowDecoderBuilderException(
        InternalRowDecoderErrorCode.forInvalidPointGeometryColumn(field.name)
      )
    }
  }
}
