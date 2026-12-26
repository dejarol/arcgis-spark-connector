package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.{EitherReq, PReqType, ResponseAsFactory, SttpEitherThrowableOrValueBuilder}
import io.github.dejarol.arcgis.spark.connector.core.models.SearchItemType
import sttp.model.Uri

/**
 * Builds a GET request that searches for a single ArcGIS item by title and type.
 *
 * @param rootUri  ArcGIS portal root URI
 * @param token    ArcGIS authentication token
 * @param title    item title to match
 * @param itemType ArcGIS item type to match
 * @since 0.4.0
 */
case class SearchSingleItemByTitleRequestBuilder(
                                                  private val rootUri: Uri,
                                                  private val token: String,
                                                  private val title: String,
                                                  private val itemType: SearchItemType
                                                )
  extends SttpEitherThrowableOrValueBuilder[SearchResponse] {

  /**
   * Completes a partial STTP request into a single-item search GET.
   *
   * @param initial partial request used as the starting point
   * @return a fully configured STTP request that decodes a [[SearchResponse]]
   * @since 0.4.0
   */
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
