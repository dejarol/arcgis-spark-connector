package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.{EitherReq, PReqType, ResponseAsFactory, SttpEitherThrowableOrValueBuilder}
import io.github.dejarol.arcgis.spark.connector.core.json.{Customizations, Json4SUtils}
import io.github.dejarol.arcgis.spark.connector.core.models.{EsriFieldType, EsriGeometryType, SearchItemType}
import org.json4s.DefaultFormats
import sttp.client4.multipart
import sttp.model.Uri

/**
 * Builds a multipart POST request that adds a definition to an ArcGIS feature service.
 *
 * @param featureServiceAdminUri admin URI of the target feature service
 * @param token                  ArcGIS authentication token
 * @param definition             layers to add to the service
 * @since 0.4.0
 */
case class AddDefinitionToServiceRequestBuilder(
                                               private val featureServiceAdminUri: Uri,
                                               private val token: String,
                                               private val definition: FeatureServiceDefinition
                                               )
  extends SttpEitherThrowableOrValueBuilder[AddDefinitionToServiceResponse] {

  /**
   * Completes a partial STTP request into an add-to-definition POST.
   *
   * @param initial partial request used as the starting point
   * @return a fully configured STTP request that decodes an [[AddDefinitionToServiceResponse]]
   * @since 0.4.0
   */
  override def build(initial: PReqType): EitherReq[Throwable, AddDefinitionToServiceResponse] = {

    initial.post(
      featureServiceAdminUri.addPath("addToDefinition")
    ).multipartBody(
      multipart("f", "json"),
      multipart("token", token),
      multipart(
        "addToDefinition", Json4SUtils.asJSONString(
          definition, DefaultFormats +
            Customizations.serializerForEnumWithAPIName[EsriGeometryType]() +
            Customizations.serializerForEnumWithAPIName[EsriFieldType]() +
            Customizations.serializerForEnumWithAPIName[SearchItemType]()
        )
      ),
      multipart("async", "false")
    ).response(
      ResponseAsFactory.eitherThrowableOr[AddDefinitionToServiceResponse]().get()
    )
  }
}
