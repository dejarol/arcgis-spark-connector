package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import org.apache.spark.sql.catalyst.InternalRow

/**
 * Decodes a Spark internal row into an ArcGIS feature.
 *
 * @since 0.4.0
 */
trait InternalRowToArcgisFeatureDecoder
  extends Serializable {

  /**
   * Converts a Spark internal row into an ArcGIS feature.
   *
   * @param row Spark internal row to decode
   * @return the corresponding ArcGIS feature
   * @since 0.4.0
   */
  def decode(row: InternalRow): ArcgisFeature

}
