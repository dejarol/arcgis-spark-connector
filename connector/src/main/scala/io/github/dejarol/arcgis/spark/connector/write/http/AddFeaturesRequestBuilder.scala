package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.{EitherReq, PReqType, ResponseAsFactory, SttpEitherThrowableOrValueBuilder}
import io.github.dejarol.arcgis.spark.connector.core.json.Json4SUtils
import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import sttp.client4.multipart
import sttp.model.Uri

/**
 * TODO
 * @param layerUri
 * @param token
 * @param features
 */
case class AddFeaturesRequestBuilder(
                                       private val layerUri: Uri,
                                       private val token: String,
                                       private val features: Seq[ArcgisFeature]
                                       )
  extends SttpEitherThrowableOrValueBuilder[AddFeaturesResponse] {

  override def build(initial: PReqType): EitherReq[Throwable, AddFeaturesResponse] = {

    initial
      .post(layerUri.addPath("addFeatures"))
      .multipartBody(
        multipart("f", "json"),
        multipart("token", token),
        multipart("features", Json4SUtils.asJSONString(features))
      ).response(
        ResponseAsFactory.eitherThrowableOr[AddFeaturesResponse]().get()
      )
  }
}
