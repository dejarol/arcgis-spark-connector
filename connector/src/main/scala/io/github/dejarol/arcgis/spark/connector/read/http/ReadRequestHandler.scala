package io.github.dejarol.arcgis.spark.connector.read.http

import io.github.dejarol.arcgis.spark.connector.core.http.BaseRequestHandler
import io.github.dejarol.arcgis.spark.connector.core.http.item.GetFeatureLayerDefinitionRequestBuilder
import io.github.dejarol.arcgis.spark.connector.core.models.FeatureLayerDefinition
import sttp.client4.SyncBackend
import sttp.model.Uri

/**
 * Sends read-related HTTP requests against an ArcGIS feature layer.
 *
 * @param backend STTP backend used to send requests
 * @since 0.1.0
 */
case class ReadRequestHandler(override protected val backend: SyncBackend)
  extends BaseRequestHandler(backend) {

  /**
   * Queries the feature layer using an HTTP POST.
   *
   * @param layerUri        URI of the feature layer
   * @param queryParameters multipart query parameters sent with the request
   * @return the query response body
   * @since 0.1.0
   */
  def queryUsingPost(
                      layerUri: Uri,
                      queryParameters: QueryLayerParameters
                    ): QueryLayerResponse = {

    unsafelySend(
      QueryLayerUsingPostRequestBuilder(
        layerUri, queryParameters
      )
    )
  }

  /**
   * Queries the feature layer for the number of matching features.
   *
   * @param layerUri  URI of the feature layer
   * @param where     optional ArcGIS `where` clause
   * @param objectIds optional object IDs that further restrict the count
   * @param token     optional ArcGIS authentication token
   * @return a response containing the matching feature count
   * @since 0.1.0
   */
  def returnCountOnly(
                       layerUri: Uri,
                       where: Option[String],
                       objectIds: Option[Seq[Int]],
                       token: Option[String]
                     ): ReturnCountOnlyResponse = {

    unsafelySend(
      ReturnCountOnlyRequestBuilder(
        layerUri, QueryLayerParameters.returnCountOnly(
          where, objectIds, token
        )
      )
    )
  }

  /**
   * Fetches the feature layer's fields and geometry type.
   *
   * When `outFields` is set, only fields whose names match (case-insensitive) are returned.
   *
   * @param layerUri  URI of the feature layer
   * @param token     optional ArcGIS authentication token
   * @param outFields optional field names used to filter the returned definition
   * @return the (possibly filtered) layer fields and the layer geometry type
   * @since 0.4.0
   */
  final def getFeatureLayerDefinition(
                                       layerUri: Uri,
                                       token: Option[String],
                                       outFields: Option[Seq[String]]
                                     ): FeatureLayerDefinition = {

    // [1.1] Retrieve the whole layer definition
    val definition = unsafelySend(
      GetFeatureLayerDefinitionRequestBuilder(
        layerUri, token
      )
    )

    // [1.2] If defined, limit the definition to desired fields
    outFields.map {
      definition.onlyWithFields
    }.getOrElse(definition)
  }
}