package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.{EitherReq, PReqType, ResponseAsSuppliers, SttpEitherThrowableOrValueBuilder}
import io.github.dejarol.arcgis.spark.connector.core.json.Json4SUtils
import sttp.client4.multipart
import sttp.model.Uri

/** TODO
 * @param rootUri
 * @param username
 * @param token
 * @param createFeatureServiceParameters
 */
case class CreateFeatureServiceRequestBuilder(
                                               private val rootUri: Uri,
                                               private val username: String,
                                               private val token: String,
                                               private val createFeatureServiceParameters: CreateFeatureServiceParameters
                                             )
  extends SttpEitherThrowableOrValueBuilder[CreateFeatureServiceResponse] {

  override def build(initial: PReqType): EitherReq[Throwable, CreateFeatureServiceResponse] = {

    initial.post(
      rootUri.addPath("content", "users", username, "createService")
    ).multipartBody(
      multipart("f", "json"),
      multipart("token", token),
      multipart("outputType", "featureService"),
      multipart("createParameters", Json4SUtils.asJSONString(createFeatureServiceParameters))
    ).response(
      ResponseAsSuppliers.eitherThrowableOr[CreateFeatureServiceResponse]().get()
    )
  }
}
