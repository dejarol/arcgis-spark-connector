package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import org.apache.spark.sql.catalyst.InternalRow
import org.json4s.JValue

/** TODO
 * @param attributesDecoders
 * @param geometryDecoder
 */
case class InternalRowToArcgisFeatureDecoderImpl(
                                                  private val attributesDecoders: Map[OrdinalColumn, SparkInternalValueDecoder],
                                                  private val geometryDecoder: GeometryDecoder
                                                )
  extends InternalRowToArcgisFeatureDecoder {

  override def decode(row: InternalRow): ArcgisFeature = {

    val attributes: Map[String, JValue] = attributesOf(row)
    val geometry: JValue = geometryDecoder.decode(row)
    ArcgisFeature(attributes, Some(geometry))
  }

  /** TODO
   * @param row
   * @return
   */
  private def attributesOf(row: InternalRow): Map[String, JValue] = {

    // Collect only not-null attributes
    attributesDecoders.collect {
      case (column, decoder) if !row.isNullAt(column.ordinal) =>
        (column.name, decoder.decode(row.get(column.ordinal, column.dtype)))
    }
  }
}
