package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.config.{BaseConfig, PropertyConversions}
import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap

/**
 * Geometry-related write options that describe how coordinates and spatial references are encoded.
 *
 * @param properties configuration entries keyed by property name
 * @since 0.4.0
 */
case class GeometryConfig(override protected val properties: CaseInsensitiveMap[String])
  extends BaseConfig(properties) {

  import GeometryConfig._

  private lazy val srOptions = propertiesStartingWithPrefix(SPATIAL_REFERENCE_KEY)

  /**
   * Returns the well-known ID of the configured spatial reference.
   *
   * @return the WKID, or `None` if unset
   * @since 0.4.0
   */
  def wkid: Option[Int] = {

    srOptions.get(WKID_KEY)
      .map(PropertyConversions.ToInteger.apply)
  }

  /**
   * Returns the latest well-known ID of the configured spatial reference.
   *
   * @return the latest WKID, or `None` if unset
   * @since 0.4.0
   */
  def latestWKID: Option[Int] = {

    srOptions.get(LATEST_WKID_KEY)
      .map(PropertyConversions.ToInteger.apply)
  }

  /**
   * Returns the name of the geometry column.
   *
   * @return the geometry column name, or `None` if unset
   * @since 0.4.0
   */
  def geometryColumnName: Option[String] = {

    get(GEOMETRY_COLUMN_NAME_KEY)
  }

  /**
   * Returns the name of the column that holds x coordinates.
   *
   * @return the x column name, or `None` if unset
   * @since 0.4.0
   */
  def xColumnName(): Option[String] = {

    get(X_KEY)
  }

  /**
   * Returns the name of the column that holds y coordinates.
   *
   * @return the y column name, or `None` if unset
   * @since 0.4.0
   */
  def yColumnName(): Option[String] = {

    get(Y_KEY)
  }
}

object GeometryConfig {

  final val GEOMETRY_COLUMN_NAME_KEY = "columnName"

  final val SPATIAL_REFERENCE_KEY = "spatialReference."

  final val WKID_KEY = "wkid"

  final val LATEST_WKID_KEY = "latestWkid"

  final val X_KEY = "x"

  final val Y_KEY = "y"
}