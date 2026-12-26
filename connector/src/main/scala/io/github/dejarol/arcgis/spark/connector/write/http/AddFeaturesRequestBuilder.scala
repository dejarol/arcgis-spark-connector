package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.{EitherReq, PReqType, ResponseAsFactory, SttpEitherThrowableOrValueBuilder}
import io.github.dejarol.arcgis.spark.connector.core.json.Json4SUtils
import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import sttp.client4.multipart
import sttp.model.Uri

/**
 * Builds a multipart POST request that adds features to an ArcGIS feature layer.
 *
 * @param layerUri URI of the target feature layer
 * @param token    ArcGIS authentication token
 * @param features features to append to the layer
 * @since 0.4.0
 */
case class AddFeaturesRequestBuilder(
                                       private val layerUri: Uri,
                                       private val token: String,
                                       private val features: Seq[ArcgisFeature]
                                       )
  extends SttpEitherThrowableOrValueBuilder[AddFeaturesResponse] {

  /**
   * Completes a partial STTP request into an add-features POST.
   *
   * @param initial partial request used as the starting point
   * @return a fully configured STTP request that decodes an [[AddFeaturesResponse]]
   * @since 0.4.0
   */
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
