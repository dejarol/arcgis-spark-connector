package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.models.SpatialReference

case class CreateFeatureServiceParameters(
                                           name: String,
                                           maxRecordCount: Int,
                                           supportedQueryFormats: String,
                                           capabilities: String,
                                           spatialReference: SpatialReference
                                         )
