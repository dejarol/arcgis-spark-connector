package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.models.FeatureLayerDefinition

/**
 * Layer definitions added to an ArcGIS feature service.
 *
 * @param layers feature layer definitions to attach to the service
 * @since 0.4.0
 */
case class FeatureServiceDefinition(
                                   layers: Seq[FeatureLayerDefinition]
                                   )
