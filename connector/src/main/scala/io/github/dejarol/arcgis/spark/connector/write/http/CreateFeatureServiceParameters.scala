package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.models.SpatialReference

/**
 * Parameters sent when creating an ArcGIS feature service.
 *
 * Construction is private; create instances via [[CreateFeatureServiceParameters.create]].
 *
 * @param name                  name of the feature service
 * @param maxRecordCount        maximum number of records returned by a query
 * @param supportedQueryFormats comma-separated query formats supported by the service
 * @param capabilities          comma-separated capabilities enabled on the service
 * @param spatialReference      optional spatial reference of the service
 * @since 0.4.0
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
   * Builds create-service parameters from typed query formats and capabilities.
   *
   * @param name                  name of the feature service
   * @param maxRecordCount        maximum number of records returned by a query
   * @param supportedQueryFormats query formats supported by the service
   * @param capabilities          capabilities enabled on the service
   * @param sr                    optional spatial reference of the service
   * @return parameters ready to send with a create-service request
   * @since 0.4.0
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
