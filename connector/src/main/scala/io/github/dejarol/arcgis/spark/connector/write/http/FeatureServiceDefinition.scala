package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.models.{EsriGeometryType, FeatureLayerField}

case class FeatureLayerDefinition(
                                 id: Int,
                                 name: String,
                                 geometryType: EsriGeometryType,
                                 fields: Seq[FeatureLayerField]
                                 )

case class FeatureServiceDefinition(
                                   layers: Seq[FeatureLayerDefinition]
                                   )
