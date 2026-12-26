package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.config.PropertyConversions
import sttp.model.Uri

/**
 * Body of an ArcGIS create-feature-service response.
 *
 * @param success           whether the service was created
 * @param itemId            optional portal item identifier of the new service
 * @param encodedServiceURL optional URL-encoded service URL
 * @param serviceurl        optional REST URL of the new service
 * @since 0.4.0
 */
case class CreateFeatureServiceResponse(
                                         success: Boolean,
                                         itemId: Option[String],
                                         encodedServiceURL: Option[String],
                                         serviceurl: Option[String]
                                       ) {

  /**
   * Converts the service REST URL to a URI, if present.
   *
   * @return the service URL as a URI, or `None` if `serviceurl` is absent
   * @since 0.4.0
   */
  def serviceURLAsUri: Option[Uri] = serviceurl.map(PropertyConversions.ToUri(_))

  /**
   * Converts the service URL to its admin REST URI, if present.
   *
   * Replaces `/rest/services/` with `/rest/admin/services/` in the returned URL.
   *
   * @return the admin service URL as a URI, or `None` if `serviceurl` is absent
   * @since 0.4.0
   */
  def serviceAdminURLAsUri: Option[Uri] = {

    serviceurl.map {
      url => PropertyConversions.ToUri(
        url.replaceFirst("/rest/services/", "/rest/admin/services/")
      )
    }
  }
}
