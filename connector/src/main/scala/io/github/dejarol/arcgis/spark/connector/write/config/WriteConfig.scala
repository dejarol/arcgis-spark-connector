package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.JavaScalaConverters
import io.github.dejarol.arcgis.spark.connector.core.config.{IOConfig, PropertyConversions}
import io.github.dejarol.arcgis.spark.connector.core.models.{ArcgisFeature, EsriGeometryType, FeatureLayerField}
import io.github.dejarol.arcgis.spark.connector.write.http.WriteRequestHandler
import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap
import org.apache.spark.sql.util.CaseInsensitiveStringMap

/** TODO
 * @param properties configuration entries keyed by property name
 */
case class WriteConfig(override protected val properties: CaseInsensitiveMap[String])
  extends IOConfig(properties) {

  import WriteConfig._

  private lazy val token: String = requestToken()

  /**
   * TODO
   * @return
   */
  def batchSize: Int = {

    getAs[Int](
      BATCH_SIZE_KEY,
      PropertyConversions.ToInteger,
      BATCH_SIZE_DEFAULT
    )
  }

  /** TODO
   * @return
   */
  def requestToken(): String = {

    maybeRequestToken match {
      case Some(value) => value
      case None => throw new RuntimeException("TODO") // TODO: custom exception
    }
  }

  /** TODO
   * @return
   */
  private def writeRequestsHandler(): WriteRequestHandler = {

    WriteRequestHandler(
      backendFactory.buildBackend()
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

  /** TODO
   * @param action
   * @tparam R
   * @return
   */
  private def withRequestHandlerDo[R](action: WriteRequestHandler => R): R = action(writeRequestsHandler())

  /** TODO
   * @return
   */
  def getFeatureLayerFieldsAndGeometry: (Seq[FeatureLayerField], EsriGeometryType) = {

    withRequestHandlerDo {
      _.getFeatureLayerFieldsAndGeometry(
        layerUri, None, maybeRequestToken
      )
    }
  }

  /**
   * TODO
   * @param features
   */
  def appendFeatures(
                    features: Seq[ArcgisFeature]
                    ): Unit = {

    withRequestHandlerDo {
      _.addFeatures(
        layerUri, token, features
      )
    }
  }
}

object WriteConfig {

  /**
   * TODO
   */
  final val BATCH_SIZE_KEY = "batchSize"

  /**
   * TODO
   */
  final val BATCH_SIZE_DEFAULT = 250

  def fromCIMap(map: CaseInsensitiveStringMap): WriteConfig = {

    WriteConfig(
      CaseInsensitiveMap(
        JavaScalaConverters.javaMapToScalaMap(map)
      )
    )
  }
}
