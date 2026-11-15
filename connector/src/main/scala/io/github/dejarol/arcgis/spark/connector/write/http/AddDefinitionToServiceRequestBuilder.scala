package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.{EitherReq, PReqType, ResponseAsFactory, SttpEitherThrowableOrValueBuilder}
import io.github.dejarol.arcgis.spark.connector.core.json.{Customizations, Json4SUtils}
import io.github.dejarol.arcgis.spark.connector.core.models.{EsriFieldType, EsriGeometryType, SearchItemType}
import org.json4s.DefaultFormats
import sttp.client4.multipart
import sttp.model.Uri

/**
 * TODO
 * @param featureServiceAdminUri
 * @param token
 * @param definition
 */
case class AddDefinitionToServiceRequestBuilder(
                                               private val featureServiceAdminUri: Uri,
                                               private val token: String,
                                               private val definition: FeatureServiceDefinition
                                               )
  extends SttpEitherThrowableOrValueBuilder[AddDefinitionToServiceResponse] {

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
