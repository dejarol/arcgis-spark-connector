package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.{EitherReq, PReqType, ResponseAsFactory, SttpEitherThrowableOrValueBuilder}
import io.github.dejarol.arcgis.spark.connector.core.json.Json4SUtils
import sttp.client4.multipart
import sttp.model.Uri

/**
 * Builds a multipart POST request that creates an ArcGIS feature service.
 *
 * @param rootUri                         ArcGIS portal root URI
 * @param username                        portal user that owns the new service
 * @param token                           ArcGIS authentication token
 * @param createFeatureServiceParameters  options used to create the feature service
 * @since 0.4.0
 */
case class CreateFeatureServiceRequestBuilder(
                                               private val rootUri: Uri,
                                               private val username: String,
                                               private val token: String,
                                               private val createFeatureServiceParameters: CreateFeatureServiceParameters
                                             )
  extends SttpEitherThrowableOrValueBuilder[CreateFeatureServiceResponse] {

  /**
   * Completes a partial STTP request into a create-service POST.
   *
   * @param initial partial request used as the starting point
   * @return a fully configured STTP request that decodes a [[CreateFeatureServiceResponse]]
   * @since 0.4.0
   */
  override def build(initial: PReqType): EitherReq[Throwable, CreateFeatureServiceResponse] = {

    initial.post(
      rootUri.addPath("content", "users", username, "createService")
    ).multipartBody(
      multipart("f", "json"),
      multipart("token", token),
      multipart("outputType", "featureService"),
      multipart("createParameters", Json4SUtils.asJSONString(createFeatureServiceParameters))
    ).response(
      ResponseAsFactory.eitherThrowableOr[CreateFeatureServiceResponse]().get()
    )
  }
}
