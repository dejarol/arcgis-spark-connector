package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.{EitherReq, PReqType, ResponseAsFactory, SttpEitherThrowableOrValueBuilder}
import sttp.client4.multipart
import sttp.model.Uri

case class DeleteItemResponse(
                               success: Boolean,
                               itemId: String
                             )

case class DeleteItemRequestBuilder(
                                   private val rootURI: Uri,
                                   private val username: String,
                                   private val token: String,
                                   private val itemId: String
                                   )
  extends SttpEitherThrowableOrValueBuilder[DeleteItemResponse] {

  override def build(initial: PReqType): EitherReq[Throwable, DeleteItemResponse] = {

    initial.post(
      rootURI.addPath("content", "users", username, "items", itemId, "delete")
    ).multipartBody(
      multipart("f", "json"),
      multipart("token", token)
    ).response(
      ResponseAsFactory.eitherThrowableOr[DeleteItemResponse]().get()
    )
  }
}
