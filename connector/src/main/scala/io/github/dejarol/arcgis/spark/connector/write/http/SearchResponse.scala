package io.github.dejarol.arcgis.spark.connector.write.http

/**
 * A single item returned by an ArcGIS portal search.
 *
 * @param id    portal item identifier
 * @param name  item name
 * @param title item title
 * @param url   REST URL of the item
 * @since 0.4.0
 */
case class SearchResponseResult(
                                 id: String,
                                 name: String,
                                 title: String,
                                 url: String
                               )

/**
 * Body of an ArcGIS portal search response.
 *
 * @param results items matching the search
 * @since 0.4.0
 */
case class SearchResponse(
                           results: Seq[SearchResponseResult]
                         ) {

  /**
   * Checks whether any search result has the given title.
   *
   * @param title item title to look for
   * @return `true` if a result with that title is present
   * @since 0.4.0
   */
  def existsResultWithTitle(title: String): Boolean = {

    results.exists {
      _.title.equals(title)
    }
  }
}
