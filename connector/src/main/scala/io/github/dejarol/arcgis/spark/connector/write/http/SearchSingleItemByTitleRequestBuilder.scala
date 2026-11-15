package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.{EitherReq, PReqType, ResponseAsFactory, SttpEitherThrowableOrValueBuilder}
import io.github.dejarol.arcgis.spark.connector.core.models.SearchItemType
import sttp.model.Uri

/** TODO
 * @param rootUri
 * @param token
 * @param title
 */
case class SearchSingleItemByTitleRequestBuilder(
                                                  private val rootUri: Uri,
                                                  private val token: String,
                                                  private val title: String,
                                                  private val itemType: SearchItemType
                                                )
  extends SttpEitherThrowableOrValueBuilder[SearchResponse] {

  override def build(initial: PReqType): EitherReq[Throwable, SearchResponse] = {

    initial.get(
      rootUri.addPath("search")
        .addParams(
          Map(
            "f" -> "json",
            "token" -> token,
            "filter" -> SearchFilterSuppliers.forItemWithTitle(title, itemType).get(),
            "num" -> "1"
          )
        )
    ).response(
      ResponseAsFactory.eitherThrowableOr[SearchResponse]().get()
    )
  }
}
