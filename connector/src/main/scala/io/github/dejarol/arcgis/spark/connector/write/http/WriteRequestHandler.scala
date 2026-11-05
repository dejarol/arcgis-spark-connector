package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.BaseRequestHandler
import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import org.json4s.JsonAST.JValue
import sttp.client4.SyncBackend
import sttp.model.Uri

/** TODO
 * @param backend STTP backend used to send requests
 */
case class WriteRequestHandler(override protected val backend: SyncBackend)
  extends BaseRequestHandler(backend) {

  /** TODO
   * @param rootUri
   * @param token
   * @param title
   * @return
   */
  def featureServiceExists(
                            rootUri: Uri,
                            token: String,
                            title: String
                          ): Boolean = {

    unsafelySend(
      SearchSingleItemByTitleRequestBuilder(
        rootUri, token, title, SearchItemType.FEATURE_SERVICE
      )
    ).existsResultWithTitle(title)
  }

  /** TODO
   * @param rootUri
   * @param username
   * @param token
   * @param createParameters
   * @return
   */
  def createFeatureService(
                            rootUri: Uri,
                            username: String,
                            token: String,
                            createParameters: CreateFeatureServiceParameters
                          ): CreateFeatureServiceResponse = {

    unsafelySend(
      CreateFeatureServiceRequestBuilder(
        rootUri, username, token, createParameters
      )
    )
  }

  /** TODO
   * @param serviceUri
   * @param token
   * @param serviceDefinition
   * @return
   */
  def addDefinitionToService(
                              serviceUri: Uri,
                              token: String,
                              serviceDefinition: FeatureServiceDefinition
                            ): AddDefinitionToServiceResponse = {

    unsafelySend(
      AddDefinitionToServiceRequestBuilder(
        serviceUri, token, serviceDefinition
      )
    )
  }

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
