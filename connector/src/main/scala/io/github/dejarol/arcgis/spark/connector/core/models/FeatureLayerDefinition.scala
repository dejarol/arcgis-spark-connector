package io.github.dejarol.arcgis.spark.connector.core.models

/**
 * Metadata describing an ArcGIS feature layer and its schema.
 *
 * @param id             layer identifier within the feature service
 * @param name           layer name
 * @param geometryType   geometry type stored by the layer
 * @param type           ArcGIS item type reported for the layer
 * @param maxRecordCount maximum number of records returned per query
 * @param fields         attribute fields exposed by the layer
 * @param objectIdField  name of the field that stores each feature's object ID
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
                                 )
  extends DefinesFieldsAndGeometry {

  /**
   * Returns the attribute field definitions included in this layer definition.
   *
   * @return the fields in their defined order
   * @since 0.4.0
   */
  override def getFields(): Seq[FeatureLayerField] = fields

  /**
   * Returns the geometry type declared by this layer definition.
   *
   * @return the ArcGIS geometry type of the layer's features
   * @since 0.4.0
   */
  override def getGeoemtryType(): EsriGeometryType = geometryType

  /**
   * Restricts this layer definition to the named fields, matching names case-insensitively.
   *
   * Retains the original field order and ignores names that do not match any field.
   *
   * @param names field names to retain; an empty sequence leaves the definition unchanged
   * @return the filtered layer definition, or this instance when `names` is empty
   * @since 0.4.0
   */
  final def onlyWithFields(names: Seq[String]): FeatureLayerDefinition = {

    val namesInLowerCase = names.map(_.toLowerCase).toSet
    if (namesInLowerCase.nonEmpty) {
      val filteredFields = getFields().filter {
        field => namesInLowerCase.contains(field.name.toLowerCase)
      }
      this.copy(fields = filteredFields)
    } else this
  }
}
