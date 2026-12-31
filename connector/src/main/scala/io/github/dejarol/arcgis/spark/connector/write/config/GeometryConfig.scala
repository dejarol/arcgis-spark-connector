package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.config.{BaseConfig, PropertyConversions}
import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap

case class GeometryConfig(override protected val properties: CaseInsensitiveMap[String])
  extends BaseConfig(properties) {

  import GeometryConfig._

  private lazy val srOptions = propertiesStartingWithPrefix(SPATIAL_REFERENCE_KEY)

  def wkid: Option[Int] = {

    srOptions.get(WKID_KEY)
      .map(PropertyConversions.ToInteger.apply)
  }

  def latestWKID: Option[Int] = {

    srOptions.get(LATEST_WKID_KEY)
      .map(PropertyConversions.ToInteger.apply)
  }

  def geometryColumnName: Option[String] = {

    get(GEOMETRY_COLUMN_NAME_KEY)
  }

  def xColumnName(): Option[String] = {

    get(X_KEY)
  }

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