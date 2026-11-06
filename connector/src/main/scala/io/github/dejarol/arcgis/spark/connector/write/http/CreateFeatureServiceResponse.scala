package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.config.PropertyConversions
import sttp.model.Uri

/** TODO
 *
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

  /**
   * TODO
   * @return
   */
  def serviceURLAsUri: Option[Uri] = serviceurl.map(PropertyConversions.ToUri(_))

  /**
   * TODO
   * @return
   */
  def serviceAdminURLAsUri: Option[Uri] = {

    serviceurl.map {
      url => PropertyConversions.ToUri(
        url.replaceFirst("/rest/services/", "/rest/admin/services/")
      )
    }
  }
}
