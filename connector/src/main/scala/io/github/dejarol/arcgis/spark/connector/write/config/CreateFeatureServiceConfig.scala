package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.config.{BaseConfig, PropertyConversions}
import io.github.dejarol.arcgis.spark.connector.core.models.SpatialReference
import io.github.dejarol.arcgis.spark.connector.write.http.{FeatureServiceCapability, FeatureServiceQueryFormat}
import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap

/**
 * TODO
 * @param properties configuration entries keyed by property name
 */
case class CreateFeatureServiceConfig(override protected val properties: CaseInsensitiveMap[String])
  extends BaseConfig(properties) {

  import CreateFeatureServiceConfig._

  /** TODO
   * @return
   */
  def maxRecordCount: Int = {

    getAs(
      MAX_RECORD_COUNT_KEY,
      PropertyConversions.ToInteger,
      MAX_RECORD_COUNT_DEFAULT
    )
  }

  /**
   * TODO
   * @return
   */
  def supportedQueryFormats: Seq[FeatureServiceQueryFormat] = {

    getAs(
      SUPPORTED_QUERY_FORMATS_KEY,
      PropertyConversions.toListOfEnumValues[FeatureServiceQueryFormat](),
      SUPPORTED_QUERY_FORMATS_DEFAULT
    )
  }

  /**
   * TODO
   * @return
   */
  def capabilities: Seq[FeatureServiceCapability] = {

    getAs(
      CAPABILITIES_KEY,
      PropertyConversions.toListOfEnumValues[FeatureServiceCapability](),
      CAPABILITIES_DEFAULT
    )
  }

  /**
   * TODO
   * @return
   */
  def wkid: Option[Int] = {

    getAs(
      WKID_KEY,
      PropertyConversions.ToInteger
    )
  }

  /**
   * TODO
   * @return
   */
  def latestWKID: Option[Int] = {

    getAs(
      LATEST_WKID_KEY,
      PropertyConversions.ToInteger
    )
  }

  /**
   * TODO
   * @return
   */
  def spatialReference: Option[SpatialReference] = {

    (wkid, latestWKID) match {
      case (None, None) => None
      case _ => Some(SpatialReference(wkid, latestWKID))
    }
  }
}

object CreateFeatureServiceConfig {

  final val MAX_RECORD_COUNT_KEY = "maxRecordCount"
  final val MAX_RECORD_COUNT_DEFAULT = 1000

  final val SUPPORTED_QUERY_FORMATS_KEY = "supportedQueryFormats"
  final val SUPPORTED_QUERY_FORMATS_DEFAULT = Seq(FeatureServiceQueryFormat.JSON)

  final val CAPABILITIES_KEY = "capabilities"
  final val CAPABILITIES_DEFAULT = Seq(
    FeatureServiceCapability.CREATE,
    FeatureServiceCapability.UPDATE,
    FeatureServiceCapability.DELETE,
    FeatureServiceCapability.QUERY,
    FeatureServiceCapability.EDITING
  )

  final val WKID_KEY = "wkid"
  final val LATEST_WKID_KEY = "latestWkid"
}
