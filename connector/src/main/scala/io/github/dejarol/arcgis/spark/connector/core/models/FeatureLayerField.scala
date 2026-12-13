package io.github.dejarol.arcgis.spark.connector.core.models

/**
 * Describes a field exposed by an ArcGIS feature layer.
 *
 * @param name  field name
 * @param type  ArcGIS field data type
 * @param alias optional display name for the field
 * @since 0.1.0
 */
case class FeatureLayerField(
                              name: String,
                              `type`: EsriFieldType,
                              alias: Option[String]
                            )

object FeatureLayerField {

  /**
   * Builds a field definition using the field name as its display alias.
   *
   * @param name field name
   * @param type ArcGIS field data type
   * @return a field definition with `alias` set to `name`
   * @since 0.4.0
   */
  def apply(
           name: String,
           `type`: EsriFieldType
           ): FeatureLayerField = {

    FeatureLayerField(
      name, `type`, Some(name)
    )
  }
}
