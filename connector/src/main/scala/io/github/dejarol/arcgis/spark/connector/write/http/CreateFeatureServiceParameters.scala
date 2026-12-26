package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.models.SpatialReference

/**
 * Parameters sent when creating an ArcGIS feature service.
 *
 * Construction is private; create instances via [[CreateFeatureServiceParameters.build]].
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

/**
 * Accumulates optional create-service attributes before producing
 * a [[CreateFeatureServiceParameters]] instance.
 *
 * Obtain an instance via [[CreateFeatureServiceParameters.build]].
 *
 * @param name name of the feature service
 * @since 0.4.0
 */
class CreateFeatureServiceParametersBuilder(
                                             private val name: String
                                           ) {

  private var maxRecordCount: Int = 1000
  private var supportedQueryFormats: Seq[FeatureServiceQueryFormat] = Seq(
    FeatureServiceQueryFormat.JSON
  )
  private var capabilities: Seq[FeatureServiceCapability] = Seq(
    FeatureServiceCapability.CREATE,
    FeatureServiceCapability.UPDATE,
    FeatureServiceCapability.DELETE,
    FeatureServiceCapability.QUERY,
    FeatureServiceCapability.EDITING
  )
  private var spatialReference: Option[SpatialReference] = None

  /**
   * Sets the maximum number of records returned by a query.
   *
   * @param maxRecordCount maximum number of records returned by a query
   * @return this builder
   * @since 0.4.0
   */
  def withMaxRecordCount(maxRecordCount: Int): CreateFeatureServiceParametersBuilder = {

    this.maxRecordCount = maxRecordCount
    this
  }

  /**
   * Sets the comma-separated query formats supported by the service.
   *
   * @param supportedQueryFormats comma-separated query formats supported by the service
   * @return this builder
   * @since 0.4.0
   */
  def withSupportedQueryFormats(supportedQueryFormats: FeatureServiceQueryFormat*): CreateFeatureServiceParametersBuilder = {

    this.supportedQueryFormats = supportedQueryFormats
    this
  }

  /**
   * Sets the comma-separated capabilities enabled on the service.
   *
   * @param capabilities comma-separated capabilities enabled on the service
   * @return this builder
   * @since 0.4.0
   */
  def withCapabilities(capabilities: FeatureServiceCapability*): CreateFeatureServiceParametersBuilder = {

    this.capabilities = capabilities
    this
  }

  /**
   * Sets the optional spatial reference of the service.
   *
   * @param spatialReference optional spatial reference of the service
   * @return this builder
   * @since 0.4.0
   */
  def withSpatialReference(spatialReference: SpatialReference): CreateFeatureServiceParametersBuilder = {

    this.spatialReference = Some(spatialReference)
    this
  }

  /**
   * Builds the create-service parameters accumulated so far.
   *
   * @return parameters ready to send with a create-service request
   * @since 0.4.0
   */
  def build(): CreateFeatureServiceParameters = {

    CreateFeatureServiceParameters(
      name,
      maxRecordCount,
      supportedQueryFormats.map(_.getAPIName).mkString(","),
      capabilities.map(_.getAPIName).mkString(","),
      spatialReference
    )
  }
}

object CreateFeatureServiceParameters {

  /**
   * Starts a builder for create-service parameters.
   *
   * @param name name of the feature service
   * @return a builder initialized with the given feature service name
   * @since 0.4.0
   */
  def build(name: String): CreateFeatureServiceParametersBuilder = new CreateFeatureServiceParametersBuilder(name)
}
