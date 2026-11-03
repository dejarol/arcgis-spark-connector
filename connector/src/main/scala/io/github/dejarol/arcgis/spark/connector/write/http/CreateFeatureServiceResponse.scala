package io.github.dejarol.arcgis.spark.connector.write.http

/** TODO
 * @param success
 * @param itemId
 * @param encodedServiceURL
 * @param serviceurl
 * @param error
 */
case class CreateFeatureServiceResponse(
                                         success: Boolean,
                                         itemId: Option[String],
                                         encodedServiceURL: Option[String],
                                         serviceurl: Option[String]
                                       ) {

  /** TODO
   * @param encoded
   * @return
   */
  def serviceAdminURL(encoded: Boolean): Option[String] = {

    val sourceURL: Option[String] = if (encoded) encodedServiceURL else serviceurl
    sourceURL.map {
      _.replaceFirst("/rest/", "/rest/admin/")
    }
  }
}
