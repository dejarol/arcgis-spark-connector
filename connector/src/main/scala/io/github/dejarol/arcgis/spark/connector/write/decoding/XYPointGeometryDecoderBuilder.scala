package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.BuilderOf
import io.github.dejarol.arcgis.spark.connector.core.schema.StructTypeExtension
import org.apache.spark.sql.types.StructType

/**
 * TODO
 */
case class XYPointGeometryDecoderBuilder(private val schema: StructType,
                                         private val xColName: String,
                                         private val yColName: String,
                                         private val wkid: Int)
  extends BuilderOf[GeometryDecoder] {

  override def build(): GeometryDecoder = {

    import StructTypeExtension._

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
      throw new InternalRowDecoderBuilderException(
        InternalRowDecoderErrorCode.forNonEligibleXYColumn(invalidColumn)
      )
    }
  }
}
