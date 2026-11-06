package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.models.FeatureLayerDefinition

/**
 * TODO
 *
 * @param layers
 */
case class FeatureServiceDefinition(
                                   layers: Seq[FeatureLayerDefinition]
                                   )
