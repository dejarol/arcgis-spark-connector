package io.github.dejarol.arcgis.spark.connector.read.config

import io.github.dejarol.arcgis.spark.connector.core.config.{BaseConfig, ExtendableConfig, PropertyConversions}
import io.github.dejarol.arcgis.spark.connector.read.http.QueryLayerParameters
import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap

/**
 * Query options sent to an ArcGIS feature layer query endpoint.
 *
 * @param properties configuration entries keyed by property name
 * @since 0.1.0
 */
case class QueryLayerConfig(override protected val properties: CaseInsensitiveMap[String])
  extends BaseConfig(properties)
    with ExtendableConfig[QueryLayerConfig] {

  import QueryLayerConfig._

  /**
   * Returns a copy of this configuration with the given option set.
   *
   * @param key   option name
   * @param value option value
   * @return a copy that includes `key`
   * @since 0.1.0
   */
  override def withOption(key: String, value: String): QueryLayerConfig = {

    this.copy(
      properties = properties + (key, value)
    )
  }

  /**
   * Returns a copy of this configuration with the given authentication token set.
   *
   * @param token ArcGIS authentication token
   * @return a copy whose `token` option is `token`
   * @since 0.2.0
   */
  def withToken(token: String): QueryLayerConfig = withOption(TOKEN, token)

  /**
   * Returns the ArcGIS authentication token, if set.
   *
   * @return the token, or `None` if unset
   * @since 0.2.0
   */
  def token: Option[String] = get(TOKEN)

  /**
   * Returns the ArcGIS `where` clause, if set.
   *
   * @return the where expression, or `None` if unset
   * @since 0.1.0
   */
  def where: Option[String] = get(WHERE_KEY)

  /**
   * Returns the ArcGIS object IDs to query, if set.
   *
   * @return the object IDs, or `None` if unset
   * @since 0.1.0
   */
  def objectIDs: Option[Seq[Int]] = getAs[Seq[Int]](OBJECT_IDS_KEY, PropertyConversions.toListOfInt)

  /**
   * Returns a copy of this configuration with the given object IDs set.
   *
   * @param ids object IDs to query
   * @return a copy whose `objectIds` option is the comma-separated `ids`
   * @since 0.1.0
   */
  def withObjectIDs(ids: Seq[Int]): QueryLayerConfig = withOption(OBJECT_IDS_KEY, ids.mkString(","))

  /**
   * Returns the output field names, if set.
   *
   * @return the field names, or `None` if unset
   * @since 0.1.0
   */
  def outFields: Option[Seq[String]] = getAs[Seq[String]](OUT_FIELDS_KEY, PropertyConversions.toListOfString)

  /**
   * Returns whether the query should include geometry, if set.
   *
   * @return `true` or `false` when the option is present, otherwise `None`
   * @since 0.1.0
   */
  def returnGeometry: Option[Boolean] = getAs[Boolean](RETURN_GEOMETRY_KEY, PropertyConversions.ToBoolean)

  /**
   * Returns the output spatial reference WKID, if set.
   *
   * @return the spatial reference identifier, or `None` if unset
   * @since 0.1.0
   */
  def outSR: Option[Int] = getAs[Int](OUT_SR_KEY, PropertyConversions.ToInteger)

  /**
   * Builds the query parameters represented by this configuration.
   *
   * @return query parameters ready to be sent to ArcGIS
   * @since 0.1.0
   */
  def asQueryParameters: QueryLayerParameters = {

    QueryLayerParameters(
      where = where,
      objectIDs = objectIDs,
      outFields = outFields,
      returnGeometry = returnGeometry,
      outSR = outSR,
      token = token
    )
  }
}

object QueryLayerConfig {

  /**
   * Property key for the ArcGIS `where` clause.
   *
   * @since 0.1.0
   */
  final val WHERE_KEY = "where"

  /**
   * Property key for the comma-separated ArcGIS object IDs.
   *
   * @since 0.1.0
   */
  final val OBJECT_IDS_KEY = "objectIds"

  /**
   * Property key for the comma-separated output field names.
   *
   * @since 0.1.0
   */
  final val OUT_FIELDS_KEY = "outFields"

  /**
   * Property key for whether the query should include geometry.
   *
   * @since 0.1.0
   */
  final val RETURN_GEOMETRY_KEY = "returnGeometry"

  /**
   * Property key for the output spatial reference WKID.
   *
   * @since 0.1.0
   */
  final val OUT_SR_KEY = "outSR"

  /**
   * Property key for the ArcGIS authentication token.
   *
   * @since 0.2.0
   */
  final val TOKEN = "token"
}
