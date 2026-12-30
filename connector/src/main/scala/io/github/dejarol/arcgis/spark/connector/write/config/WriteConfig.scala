package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.JavaScalaConverters
import io.github.dejarol.arcgis.spark.connector.core.config.{IOConfig, PropertyConversions}
import io.github.dejarol.arcgis.spark.connector.core.models.{ArcgisFeature, DefinesFieldsAndGeometry, SpatialReference}
import io.github.dejarol.arcgis.spark.connector.write.http.WriteRequestHandler
import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap
import org.apache.spark.sql.util.CaseInsensitiveStringMap

/**
 * Spark DataSource write options for appending features to an ArcGIS feature layer.
 *
 * @param properties configuration entries keyed by property name
 * @since 0.4.0
 */
case class WriteConfig(override protected val properties: CaseInsensitiveMap[String])
  extends IOConfig(properties) {

  import WriteConfig._

  private lazy val token: String = generateToken()

  /**
   * Requests an ArcGIS token using the configured authentication options.
   *
   * @return the generated token
   * @throws RuntimeException if root URL or credentials are missing
   * @since 0.4.0
   */
  def generateToken(): String = {

    maybeRequestToken match {
      case Some(value) => value
      case None => throw new RuntimeException("TODO") // TODO: custom exception
    }
  }

  /**
   * Returns the number of features sent in each write request.
   *
   * @return the configured batch size, or `250` when unset
   * @since 0.4.0
   */
  def batchSize: Int = {

    getAs[Int](
      BATCH_SIZE_KEY,
      PropertyConversions.ToInteger,
      BATCH_SIZE_DEFAULT
    )
  }

  def spatialReference: Option[SpatialReference] = {

    val srOptions = propertiesStartingWithPrefix(SPATIAL_REFERENCE)
    val wkid = srOptions.get("wkid").map(PropertyConversions.ToInteger.apply)
    val latestWKID = srOptions.get("latestWkid").map(PropertyConversions.ToInteger.apply)
    (wkid, latestWKID) match {
      case (None, None) => None
      case _ => Some(SpatialReference(wkid, latestWKID))
    }
  }

  /**
   * Builds a write request handler with the default STTP backend and a generated token.
   *
   * @return a handler bound to the configured authentication options
   * @since 0.4.0
   */
  private def writeRequestsHandler(): WriteRequestHandler = {

    WriteRequestHandler(
      backendFactory.buildBackend(),
      authConfig.rootURI,
      token
    )
  }

  /**
   * Requests an ArcGIS token when authentication options are complete.
   *
   * @return the generated token, or `None` if root URL or credentials are missing
   * @since 0.3.0
   */
  private def maybeRequestToken: Option[String] = {

    maybeRequestTokenUsingHandler(
      writeRequestsHandler()
    )
  }

  /**
   * Runs an action against a request handler that uses the default STTP backend.
   *
   * @param action function applied to the request handler
   * @tparam R result type of `action`
   * @return the result of `action`
   * @since 0.4.0
   */
  private def withRequestHandlerDo[R](action: WriteRequestHandler => R): R = action(writeRequestsHandler())

  /**
   * Fetches the feature layer's fields and geometry type from ArcGIS.
   *
   * @return the layer fields and geometry type
   * @since 0.4.0
   */
  def getFeatureLayerDefinition: DefinesFieldsAndGeometry = {

    withRequestHandlerDo {
      _.getFeatureLayerDefinition(layerUri)
    }
  }

  /**
   * Appends the given features to the configured feature layer.
   *
   * @param features features to add
   * @since 0.4.0
   */
  def appendFeatures(
                    features: Seq[ArcgisFeature]
                    ): Unit = {

    withRequestHandlerDo {
      _.addFeatures(layerUri, features)
    }
  }
}

object WriteConfig {

  /**
   * Property key for the number of features sent in each write request.
   *
   * @since 0.4.0
   */
  final val BATCH_SIZE_KEY = "batchSize"

  /**
   * Batch size used when none is configured.
   *
   * @since 0.4.0
   */
  final val BATCH_SIZE_DEFAULT = 250

  final val SPATIAL_REFERENCE = "spatialReference."

  /**
   * Builds a write configuration from a Spark options map.
   *
   * @param map case-insensitive Spark options
   * @return a write configuration backed by `map`
   * @since 0.4.0
   */
  def fromCIMap(map: CaseInsensitiveStringMap): WriteConfig = {

    WriteConfig(
      CaseInsensitiveMap(
        JavaScalaConverters.javaMapToScalaMap(map)
      )
    )
  }
}
