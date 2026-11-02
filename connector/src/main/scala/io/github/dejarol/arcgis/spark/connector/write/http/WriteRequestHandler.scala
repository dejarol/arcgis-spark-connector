package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.BaseRequestHandler
import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import sttp.client4.SyncBackend
import sttp.model.Uri

/** TODO
 * @param backend STTP backend used to send requests
 */
case class WriteRequestHandler(override protected val backend: SyncBackend)
  extends BaseRequestHandler(backend) {

  /** TODO
   * @param layerUri
   * @param features
   * @param token
   * @return
   */
  def addFeatures(
                   layerUri: Uri,
                   token: String,
                   features: Seq[ArcgisFeature],
                 ): AddFeaturesResponse = {

    unsafelySend(
      AddFeaturesRequestBuilder(
        layerUri, token, features
      )
    )
  }
}
