package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.schema.StructTypeExtension
import io.github.dejarol.arcgis.spark.connector.core.IllegalGeometryColumnException
import org.apache.spark.sql.types.StructType

/**
 * Builds a decoder for an embedded point geometry column.
 *
 * @param schema    Spark schema of the rows to decode
 * @param fieldName name of the geometry column
 * @since 0.4.0
 */
case class EmbeddedPointGeometryColumnDecoderBuilder(
                                                      private val schema: StructType,
                                                      private val fieldName: String
                                                    )
  extends GeometryDecoderBuilder {

  /**
   * Creates a decoder after validating that the named field is a point geometry struct.
   *
   * @return a decoder bound to the geometry column
   * @throws IllegalGeometryColumnException if the field is not a struct with `x`, `y`, and `spatialReference`
   * @since 0.4.0
   */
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
