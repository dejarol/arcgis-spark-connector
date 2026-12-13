package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.BaseRequestHandler
import io.github.dejarol.arcgis.spark.connector.core.http.item.GetFeatureLayerDefinitionRequestBuilder
import io.github.dejarol.arcgis.spark.connector.core.models.{ArcgisFeature, FeatureLayerDefinition, SearchItemType}
import sttp.client4.SyncBackend
import sttp.model.Uri

/** TODO
 * @param backend STTP backend used to send requests
 */
case class WriteRequestHandler(
                                override protected val backend: SyncBackend,
                                private val rootURI: Uri,
                                private val token: String
                              )
  extends BaseRequestHandler(backend) {

  /**
   * TODO
   * @param title
   * @return
   */
  def maybeFeatureServiceWithTitle(title: String): Option[SearchResponseResult] = {

    unsafelySend(
      SearchSingleItemByTitleRequestBuilder(
        rootURI, token, title, SearchItemType.FEATURE_SERVICE
      )
    ).results.headOption
  }

  /** TODO
   * @param title
   * @return
   */
  def featureServiceExists(title: String): Boolean = maybeFeatureServiceWithTitle(title).isDefined

  /** TODO
   * @param username
   * @param createParameters
   * @return
   */
  def createFeatureService(
                            username: String,
                            createParameters: CreateFeatureServiceParameters
                          ): CreateFeatureServiceResponse = {

    unsafelySend(
      CreateFeatureServiceRequestBuilder(
        rootURI, username, token, createParameters
      )
    )
  }

  /** TODO
   * @param layerURI
   * @return
   */
  def getFeatureLayerDefinition(
                                 layerURI: Uri
                               ): FeatureLayerDefinition = {

    unsafelySend(
      GetFeatureLayerDefinitionRequestBuilder(
        layerURI, Some(token)
      )
    )
  }

  /** TODO
   * @param serviceUri
   * @param serviceDefinition
   * @return
   */
  def addDefinitionToService(
                              serviceUri: Uri,
                              serviceDefinition: FeatureServiceDefinition
                            ): AddDefinitionToServiceResponse = {

    unsafelySend(
      AddDefinitionToServiceRequestBuilder(
        serviceUri, token, serviceDefinition
      )
    )
  }

  /** TODO
   * @param username
   * @param itemID
   * @return
   */
  def deleteItem(
                  username: String,
                  itemID: String
                ): DeleteItemResponse = {

    unsafelySend(
      DeleteItemRequestBuilder(
        rootURI, username, token, itemID
      )
    )
  }

  /**
   * TODO
   * @param username
   * @param createParameters
   * @param serviceDefinition
   * @return
   */
  def createFeatureServiceWithDefinition(
                                          username: String,
                                          createParameters: CreateFeatureServiceParameters,
                                          serviceDefinition: FeatureServiceDefinition
                                        ): Unit = {

    val createServiceResponse = createFeatureService(username, createParameters)
    val addDefinitionResponse = createServiceResponse.serviceAdminURLAsUri.map {
      url => addDefinitionToService(url, serviceDefinition)
    }
  }

  /** TODO
   * @param layerUri
   * @param features
   * @param token
   * @return
   */
  def addFeatures(
                   layerUri: Uri,
                   features: Seq[ArcgisFeature],
                 ): AddFeaturesResponse = {

    unsafelySend(
      AddFeaturesRequestBuilder(
        layerUri, token, features
      )
    )
  }
}
