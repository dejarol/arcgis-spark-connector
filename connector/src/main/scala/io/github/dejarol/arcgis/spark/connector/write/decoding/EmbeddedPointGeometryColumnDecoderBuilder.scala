package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.schema.StructTypeExtension
import io.github.dejarol.arcgis.spark.connector.core.{BuilderOf, IllegalGeometryColumnException}
import org.apache.spark.sql.types.StructType

/**
 * TODO
 * @param schema
 * @param fieldName
 */
case class EmbeddedPointGeometryColumnDecoderBuilder(
                                                      private val schema: StructType,
                                                      private val fieldName: String
                                                    )
  extends BuilderOf[EmbeddedPointGeometryColumnDecoder] {

  override def build(): EmbeddedPointGeometryColumnDecoder = {

    import StructTypeExtension._

    // [1] If it's a struct, proceed in the evaluation
    schema(fieldName).dataType match {

      // [1.1] Does the field define both 'x', 'y' and 'spatialReference' ?
      case s: StructType if
        s.containsBothXAndYCoordinates() &
          s.containsSpatialReference() =>
        EmbeddedPointGeometryColumnDecoder(
          schema.unsafeIndexOfField(fieldName), s.unsafeSpatialReferenceSchema()
        )
        // If not a struct, throw an appropriate exception
      case _ => throw IllegalGeometryColumnException.forPoints(fieldName)
    }
  }
}
