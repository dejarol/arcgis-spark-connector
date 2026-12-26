package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.config.{BaseConfig, PropertyConversions}
import io.github.dejarol.arcgis.spark.connector.core.models.SpatialReference
import io.github.dejarol.arcgis.spark.connector.write.http.{FeatureServiceCapability, FeatureServiceQueryFormat}
import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap

/**
 * Options used when creating an ArcGIS feature service.
 *
 * @param properties configuration entries keyed by property name
 * @since 0.4.0
 */
case class CreateFeatureServiceConfig(override protected val properties: CaseInsensitiveMap[String])
  extends BaseConfig(properties) {

  import CreateFeatureServiceConfig._

  /**
   * Returns the maximum number of records returned by a query.
   *
   * @return the configured count, or `1000` when unset
   * @since 0.4.0
   */
  def maxRecordCount: Int = {

    getAs(
      MAX_RECORD_COUNT_KEY,
      PropertyConversions.ToInteger,
      MAX_RECORD_COUNT_DEFAULT
    )
  }

  /**
   * Returns the query formats supported by the feature service.
   *
   * @return the configured formats, or JSON when unset
   * @since 0.4.0
   */
  def supportedQueryFormats: Seq[FeatureServiceQueryFormat] = {

    getAs(
      SUPPORTED_QUERY_FORMATS_KEY,
      PropertyConversions.toListOfEnumValues[FeatureServiceQueryFormat](),
      SUPPORTED_QUERY_FORMATS_DEFAULT
    )
  }

  /**
   * Returns the capabilities enabled on the feature service.
   *
   * @return the configured capabilities, or create, update, delete, query, and editing when unset
   * @since 0.4.0
   */
  def capabilities: Seq[FeatureServiceCapability] = {

    getAs(
      CAPABILITIES_KEY,
      PropertyConversions.toListOfEnumValues[FeatureServiceCapability](),
      CAPABILITIES_DEFAULT
    )
  }

  /**
   * Returns the well-known ID of the spatial reference, if set.
   *
   * @return the WKID, or `None` if unset
   * @since 0.4.0
   */
  def wkid: Option[Int] = {

    getAs(
      WKID_KEY,
      PropertyConversions.ToInteger
    )
  }

  /**
   * Returns the latest well-known ID of the spatial reference, if set.
   *
   * @return the latest WKID, or `None` if unset
   * @since 0.4.0
   */
  def latestWKID: Option[Int] = {

    getAs(
      LATEST_WKID_KEY,
      PropertyConversions.ToInteger
    )
  }

  /**
   * Builds a spatial reference from the configured well-known IDs.
   *
   * @return a spatial reference when `wkid` or `latestWKID` is set, otherwise `None`
   * @since 0.4.0
   */
  def spatialReference: Option[SpatialReference] = {

    (wkid, latestWKID) match {
      case (None, None) => None
      case _ => Some(SpatialReference(wkid, latestWKID))
    }
  }
}

object CreateFeatureServiceConfig {

  /**
   * Property key for the maximum number of records returned by a query.
   *
   * @since 0.4.0
   */
  final val MAX_RECORD_COUNT_KEY = "maxRecordCount"

  /**
   * Maximum record count used when none is configured.
   *
   * @since 0.4.0
   */
  final val MAX_RECORD_COUNT_DEFAULT = 1000

  /**
   * Property key for the comma-separated query formats supported by the feature service.
   *
   * @since 0.4.0
   */
  final val SUPPORTED_QUERY_FORMATS_KEY = "supportedQueryFormats"

  /**
   * Query formats used when none are configured.
   *
   * @since 0.4.0
   */
  final val SUPPORTED_QUERY_FORMATS_DEFAULT = Seq(FeatureServiceQueryFormat.JSON)

  /**
   * Property key for the comma-separated capabilities enabled on the feature service.
   *
   * @since 0.4.0
   */
  final val CAPABILITIES_KEY = "capabilities"

  /**
   * Capabilities used when none are configured.
   *
   * @since 0.4.0
   */
  final val CAPABILITIES_DEFAULT = Seq(
    FeatureServiceCapability.CREATE,
    FeatureServiceCapability.UPDATE,
    FeatureServiceCapability.DELETE,
    FeatureServiceCapability.QUERY,
    FeatureServiceCapability.EDITING
  )

  /**
   * Property key for the well-known ID of the spatial reference.
   *
   * @since 0.4.0
   */
  final val WKID_KEY = "wkid"

  /**
   * Property key for the latest well-known ID of the spatial reference.
   *
   * @since 0.4.0
   */
  final val LATEST_WKID_KEY = "latestWkid"
}
