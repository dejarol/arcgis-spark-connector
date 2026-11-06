package io.github.dejarol.arcgis.spark.connector.core.models

import io.github.dejarol.arcgis.spark.connector.write.http.SearchItemType


/**
 * Describes the schema and query limits of an ArcGIS feature layer.
 *
 * @param id             layer identifier within its feature service
 * @param name           layer name
 * @param geometryType   geometry type stored by the layer
 * @param maxRecordCount maximum number of records returned per query
 * @param fields         fields exposed by the layer
 * @since 0.1.0
 */
case class FeatureLayerDefinition(
                                   id: Int,
                                   name: String,
                                   geometryType: EsriGeometryType,
                                   `type`: SearchItemType,
                                   maxRecordCount: Int,
                                   fields: Seq[FeatureLayerField],
                                   objectIdField: String
                                 ) {

  /** TODO
   * @param names
   * @return
   */
  def onlyWithFields(names: Seq[String]): FeatureLayerDefinition = {

    val namesInLowerCase = names.map(_.toLowerCase).toSet
    if (namesInLowerCase.nonEmpty) {
      val filteredFields = fields.filter {
        field => namesInLowerCase.contains(field.name.toLowerCase)
      }
      this.copy(fields = filteredFields)
    } else this
  }
}
