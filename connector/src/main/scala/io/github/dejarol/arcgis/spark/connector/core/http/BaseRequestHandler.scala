package io.github.dejarol.arcgis.spark.connector.core.http

import io.github.dejarol.arcgis.spark.connector.core.http.auth.{GenerateTokenParameters, GenerateTokenRequestBuilder}
import io.github.dejarol.arcgis.spark.connector.core.http.item.GetFeatureLayerDefinitionRequestBuilder
import io.github.dejarol.arcgis.spark.connector.core.models.{EsriGeometryType, FeatureLayerField}
import sttp.client4.SyncBackend
import sttp.model.Uri

/**
 * Sends STTP requests through a synchronous backend and unwraps the response body.
 *
 * @param backend STTP backend used to send requests
 * @since 0.1.0
 */
class BaseRequestHandler(protected val backend: SyncBackend) {

  /**
   * Sends a request and returns its successful response body.
   *
   * @param request request builder to execute
   * @tparam R expected response body type
   * @return the successful response body
   * @throws Throwable the underlying throwable if the request body was a `Left`
   * @since 0.1.0
   */
  protected def unsafelySend[R](request: SttpEitherThrowableOrValueBuilder[R]): R = {

    request.build(
      initialRequest()
    ).send(backend).body match {
      case Right(value) => value
      case Left(throwable) => throw throwable
    }
  }

  /**
   * Requests an ArcGIS authentication token.
   *
   * @param rootUrl    ArcGIS root URL used for token generation
   * @param parameters credentials and options sent with the generate-token request
   * @return the generated token
   * @since 0.2.0
   */
  final def requestToken(
                          rootUrl: Uri,
                          parameters: GenerateTokenParameters
                        ): String = {

    unsafelySend(
      GenerateTokenRequestBuilder(
        rootUrl, parameters
      )
    ).token
  }

  /**
   * Fetches the feature layer's fields and geometry type.
   *
   * When `outFields` is set, only fields whose names match (case-insensitive) are returned.
   *
   * @param layerUri  URI of the feature layer
   * @param outFields optional output field names used to filter the layer definition
   * @param token     optional ArcGIS authentication token
   * @return the (possibly filtered) layer fields and the layer geometry type
   * @since 0.1.0
   */
  final def getFeatureLayerFieldsAndGeometry(
                                              layerUri: Uri,
                                              outFields: Option[Seq[String]],
                                              token: Option[String]
                                            ): (Seq[FeatureLayerField], EsriGeometryType) = {

    // [1.1] Retrieve the whole layer definition
    val featureLayerDefinition = unsafelySend(
      GetFeatureLayerDefinitionRequestBuilder(layerUri, token)
    )

    // [1.2] Filter the layer fields, if outFields is specified
    val allFeatureLayerFields = featureLayerDefinition.fields
    val maybeFilteredFeatureLayerFields = outFields.map {
      fields => allFeatureLayerFields.filter {
        field => fields.exists {
          _.equalsIgnoreCase(field.name)
        }
      }
    }.getOrElse(allFeatureLayerFields)

    // [1.3] Return the filtered layer fields
    (
      maybeFilteredFeatureLayerFields,
      featureLayerDefinition.geometryType
    )
  }
}
