package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.{EitherReq, PReqType, ResponseAsSuppliers, SttpEitherThrowableOrValueBuilder}
import io.github.dejarol.arcgis.spark.connector.core.json.{Customizations, Json4SUtils}
import io.github.dejarol.arcgis.spark.connector.core.models.{EsriFieldType, EsriGeometryType}
import sttp.client4.multipart
import sttp.model.Uri

case class AddDefinitionToServiceRequestBuilder(
                                               private val featureServiceUri: Uri,
                                               private val token: String,
                                               private val definition: FeatureServiceDefinition
                                               )
  extends SttpEitherThrowableOrValueBuilder[AddDefinitionToServiceResponse] {

  override def build(initial: PReqType): EitherReq[Throwable, AddDefinitionToServiceResponse] = {

    initial.post(
      featureServiceUri.addPath("addToDefinition")
    ).multipartBody(
      multipart("f", "json"),
      multipart("token", token),
      multipart("addToDefinition", Json4SUtils.asJSONString(definition)),
      multipart("async", "false")
    ).response(
      ResponseAsSuppliers.eitherThrowableOr[AddDefinitionToServiceResponse](
        Customizations.serializerForEnumWithAPIName[EsriGeometryType](),
        Customizations.serializerForEnumWithAPIName[EsriFieldType]()
      ).get()
    )
  }
}
