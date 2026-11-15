package io.github.dejarol.arcgis.spark.connector.core.models

/**
 * @param id
 * @param name
 * @param geometryType
 * @param `type`
 * @param maxRecordCount
 * @param fields
 * @param objectIdField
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

  override def getFields(): Seq[FeatureLayerField] = fields

  override def getGeoemtryType(): EsriGeometryType = geometryType

  /**
   * TODO
   * @param names
   * @return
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
