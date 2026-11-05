package io.github.dejarol.arcgis.spark.connector.write.http

/** TODO
 * @param id
 * @param name
 * @param title
 * @param url
 */
case class SearchResponseResult(
                                 id: String,
                                 name: String,
                                 title: String,
                                 url: String
                               )

/** TODO
 * @param results
 */
case class SearchResponse(
                           results: Seq[SearchResponseResult]
                         ) {

  /** TODO
   * @param title
   * @return
   */
  def existsResultWithTitle(title: String): Boolean = {

    results.exists {
      _.title.equals(title)
    }
  }
}
