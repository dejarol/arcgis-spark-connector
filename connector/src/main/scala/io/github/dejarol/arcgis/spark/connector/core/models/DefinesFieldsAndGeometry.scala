package io.github.dejarol.arcgis.spark.connector.core.models

/**
 * TODO
 */
trait DefinesFieldsAndGeometry {

  /** TODO
   * @return
   */
  def getFields(): Seq[FeatureLayerField]

  /** TODO
   * @return
   */
  def getGeoemtryType(): EsriGeometryType
}
