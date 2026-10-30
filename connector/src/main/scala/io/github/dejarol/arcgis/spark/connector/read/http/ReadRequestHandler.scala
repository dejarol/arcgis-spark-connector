package io.github.dejarol.arcgis.spark.connector.read.http

import io.github.dejarol.arcgis.spark.connector.core.http.BaseRequestHandler
import io.github.dejarol.arcgis.spark.connector.read.models.{QueryLayerResponse, ReturnCountOnlyResponse}
import io.github.dejarol.arcgis.spark.connector.read.{QueryLayerParameters, QueryLayerUsingPostRequestBuilder}
import sttp.client4.{DefaultSyncBackend, SyncBackend}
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
}

object ReadRequestHandler {

  /**
   * Creates a handler that uses STTP's default synchronous backend.
   *
   * @return a request handler backed by the default STTP backend
   * @since 0.1.0
   */
  def withDefaultBackend(): ReadRequestHandler = {

    new ReadRequestHandler(
      DefaultSyncBackend()
    )
  }
}
