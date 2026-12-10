package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.models.SpatialReference

/**
 * TODO
 *
 * @param name
 * @param maxRecordCount
 * @param supportedQueryFormats
 * @param capabilities
 * @param spatialReference
 */
case class CreateFeatureServiceParameters private(
                                                   name: String,
                                                   maxRecordCount: Int,
                                                   supportedQueryFormats: String,
                                                   capabilities: String,
                                                   spatialReference: Option[SpatialReference]
                                                 )

object CreateFeatureServiceParameters {

  /**
   * TODO
   * @param name
   * @param maxRecordCount
   * @param supportedQueryFormats
   * @param capabilities
   * @param sr
   * @return
   */
  def create(
              name: String,
              maxRecordCount: Int,
              supportedQueryFormats: Seq[FeatureServiceQueryFormat],
              capabilities: Seq[FeatureServiceCapability],
              sr: Option[SpatialReference]
            ): CreateFeatureServiceParameters = {

    CreateFeatureServiceParameters(
      name,
      maxRecordCount,
      supportedQueryFormats.map(_.name()).mkString(","),
      capabilities.map(_.getAPIName).mkString(","),
      sr
    )
  }
}
