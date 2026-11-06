package io.github.dejarol.arcgis.spark.connector.core.config

import io.github.dejarol.arcgis.spark.connector.core.http.{BackendFactory, BaseRequestHandler, DefaultSyncBackendFactory, DisabledCertValidationBackendFactory}
import org.apache.spark.internal.Logging
import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap
import sttp.model.Uri

class IOConfig(override protected val properties: CaseInsensitiveMap[String])
  extends BaseConfig(properties)
    with Logging {

  import IOConfig._

  /**
   * Returns the STTP backend factory selected by the certificate-validation option.
   *
   * @return [[DisabledCertValidationBackendFactory]] when disabled, otherwise [[DefaultSyncBackendFactory]]
   * @since 0.2.0
   */
  final def backendFactory: BackendFactory = {

    val disableCertValidation = getAs[Boolean](
      DISABLE_CERT_VALIDATION, PropertyConversions.ToBoolean, false
    )
    if (disableCertValidation) {
      log.warn("Disabling certificate validation is highly discouraged. Use it at your own risk")
      DisabledCertValidationBackendFactory
    } else {
      DefaultSyncBackendFactory
    }
  }

  /**
   * Returns authentication options taken from properties prefixed with <b>auth.</b>
   *
   * @return an authentication configuration with the prefix stripped from each key
   * @since 0.2.0
   */
  final def authConfig: AuthConfig = {

    AuthConfig(
      propertiesStartingWithPrefix(AUTH_PREFIX)
    )
  }

  /**
   * Returns the URI of the ArcGIS feature layer to read.
   *
   * @return the parsed layer URI
   * @since 0.1.0
   */
  final def layerUri: Uri = {

    getAs[Uri](LAYER_URI_KEY, PropertyConversions.ToUri).orElse(
      getAs[Uri]("path", PropertyConversions.ToUri)
    ).getOrElse {
      throw new NoSuchPropertyException(
        f"Neither 'path' or '$LAYER_URI_KEY' options were defined. " +
          f"Please set one of the two for reading data from ARCGIS"
      )
    }
  }

  /**
   * Requests an ArcGIS token when authentication options are complete.
   *
   * @return the generated token, or `None` if root URL or credentials are missing
   * @since 0.2.0
   */
  protected final def maybeRequestTokenUsingHandler(handler: BaseRequestHandler): Option[String] = {

    val config = authConfig
    for {
      url <- config.safeRootURI
      parameters <- config.safeGenerateTokenParameters
    } yield handler.requestToken(url, parameters)
  }

  protected final def requestTokenUsingHandler(handler: BaseRequestHandler): String = {

    handler.requestToken(
      authConfig.rootURI,
      authConfig.generateTokenParameters
    )
  }
}

object IOConfig {

  /**
   * Property key for the feature layer URI.
   *
   * @since 0.1.0
   */
  final val LAYER_URI_KEY = "layerUri"

  /**
   * Property key for disabling TLS certificate validation.
   *
   * @since 0.2.0
   */
  final val DISABLE_CERT_VALIDATION = "disableCertValidation"

  /**
   * Prefix of properties forwarded to [[AuthConfig]].
   *
   * @since 0.2.0
   */
  final val AUTH_PREFIX = "auth."
}
