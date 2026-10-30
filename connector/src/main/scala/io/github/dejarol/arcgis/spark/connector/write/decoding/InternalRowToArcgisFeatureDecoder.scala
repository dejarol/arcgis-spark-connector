package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import org.apache.spark.sql.catalyst.InternalRow

/**
 * TODO
 */
trait InternalRowToArcgisFeatureDecoder
  extends Serializable {

  /** TODO
   * @param row
   * @return
   */
  def decode(row: InternalRow): ArcgisFeature

}
