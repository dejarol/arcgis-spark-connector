package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.schema.{SparkGeometryTypes, StructTypeExtension}
import org.apache.spark.sql.catalyst.InternalRow
import org.apache.spark.sql.types.{DataTypes, StructType}
import org.json4s.{JField, JObject, JValue}

case class PointGeometryDecoder(
                                 private val doubleDecoder: DoubleDecoder,
                                 private val srDecoder: SparkInternalValueDecoder
                               )
  extends SparkInternalValueDecoder {
  /**TODO
   * @since 0.4.0
   */
  override def decode(value: Any): JValue = {

    val valueAsRow = value.asInstanceOf[InternalRow]
    val x = JField("x", doubleDecoder.decode(valueAsRow.get(0, DataTypes.DoubleType)))
    val y = JField("y", doubleDecoder.decode(valueAsRow.get(1, DataTypes.DoubleType)))
    val sr = JField("spatialReference", srDecoder.decode(valueAsRow.get(2, SparkGeometryTypes.SPATIAL_REFERENCE_TYPE)))
    JObject(
      Seq(x, y, sr): _*
    )
  }
}

object PointGeometryDecoder {

  def build(
           schema: StructType
           ): PointGeometryDecoder = {

    import StructTypeExtension._

    if (schema.containsSpatialReference()) {
      null
    } else {
      null
    }
  }
}