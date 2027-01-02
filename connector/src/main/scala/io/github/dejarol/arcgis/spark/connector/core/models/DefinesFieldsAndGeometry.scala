package io.github.dejarol.arcgis.spark.connector.core.models

/**
 * Describes the attribute fields and geometry type of an ArcGIS feature layer.
 *
 * @since 0.4.0
 */
trait DefinesFieldsAndGeometry {

  /**
   * Returns the layer's attribute field definitions.
   *
   * @return the attribute fields exposed by this definition
   * @since 0.4.0
   */
  def getFields(): Seq[FeatureLayerField]

  /**
   * Returns the layer's geometry type.
   *
   * @return the ArcGIS geometry type of the layer's features
   * @since 0.4.0
   */
  def getGeometryType(): EsriGeometryType

  /**
   * TODO
   * @return
   */
  def getFieldsAsMap(): Map[String, FeatureLayerField] = {

    getFields().map {
      field => (field.name, field)
    }.toMap
  }
}
