package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.BaseRequestHandler
import io.github.dejarol.arcgis.spark.connector.core.http.item.GetFeatureLayerDefinitionRequestBuilder
import io.github.dejarol.arcgis.spark.connector.core.models.{ArcgisFeature, FeatureLayerDefinition, SearchItemType}
import sttp.client4.SyncBackend
import sttp.model.Uri

/**
 * Sends write-related HTTP requests against ArcGIS feature services and layers.
 *
 * @param backend STTP backend used to send requests
 * @param rootURI ArcGIS portal root URI used to search, create, and delete items
 * @param token   ArcGIS authentication token sent with each request
 * @since 0.4.0
 */
case class WriteRequestHandler(
                                override protected val backend: SyncBackend,
                                private val rootURI: Uri,
                                private val token: String
                              )
  extends BaseRequestHandler(backend) {

  /**
   * Searches for a feature service whose title matches the given name.
   *
   * @param title feature service title to look up
   * @return the first matching search result, or `None` if none was found
   * @since 0.4.0
   */
  def maybeFeatureServiceWithTitle(title: String): Option[SearchResponseResult] = {

    unsafelySend(
      SearchSingleItemByTitleRequestBuilder(
        rootURI, token, title, SearchItemType.FEATURE_SERVICE
      )
    ).results.headOption
  }

  /**
   * Checks whether a feature service with the given title already exists.
   *
   * @param title feature service title to look up
   * @return `true` if a matching feature service was found
   * @since 0.4.0
   */
  def featureServiceExists(title: String): Boolean = maybeFeatureServiceWithTitle(title).isDefined

  /**
   * Creates a new ArcGIS feature service for the given user.
   *
   * @param username         portal user that owns the new service
   * @param createParameters options used to create the feature service
   * @return the create-service response
   * @since 0.4.0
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

  /**
   * Fetches the definition of a feature layer.
   *
   * @param layerURI URI of the feature layer
   * @return the layer fields and geometry type
   * @since 0.4.0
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

  /**
   * Adds a layer definition to an existing feature service.
   *
   * @param serviceUri        admin URI of the feature service
   * @param serviceDefinition layers to add to the service
   * @return the add-to-definition response
   * @since 0.4.0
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

  /**
   * Deletes a portal item owned by the given user.
   *
   * @param username portal user that owns the item
   * @param itemID   identifier of the item to delete
   * @return the delete-item response
   * @since 0.4.0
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
   * Creates a feature service and, when a service URL is returned, adds the given definition to it.
   *
   * @param username          portal user that owns the new service
   * @param createParameters  options used to create the feature service
   * @param serviceDefinition layers to add after the service is created
   * @return the add-to-definition response, or `None` if the create response had no service URL
   * @since 0.4.0
   */
  def createFeatureServiceWithDefinition(
                                          username: String,
                                          createParameters: CreateFeatureServiceParameters,
                                          serviceDefinition: FeatureServiceDefinition
                                        ): Option[AddDefinitionToServiceResponse] = {

    createFeatureService(username, createParameters)
      .serviceAdminURLAsUri.map {
        url => addDefinitionToService(url, serviceDefinition)
    }
  }

  /**
   * Adds features to a feature layer.
   *
   * @param layerUri URI of the target feature layer
   * @param features features to append to the layer
   * @return the add-features response
   * @since 0.4.0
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
