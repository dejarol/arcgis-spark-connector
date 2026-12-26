package io.github.dejarol.arcgis.spark.connector

import io.github.dejarol.arcgis.spark.connector.core.http.auth.GenerateTokenParameters
import io.github.dejarol.arcgis.spark.connector.core.http.{BaseRequestHandler, DefaultSyncBackendFactory}
import sttp.model.Uri

import java.time.Duration

/**
 * Shared ArcGIS credentials, root URI, and authentication token for integration tests.
 *
 * @since 0.4.0
 */
object ArcgisIntegrationSingleton
  extends IntegrationSecretsSupplier
    with URIMixins {

  private lazy val SECRETS_SUPPLIER: IntegrationSecretsSupplier = IntegrationSecretsSuppliers.create()
  private var TOKEN: Option[String] = None

  /**
   * Returns the ArcGIS deployment root URL.
   *
   * @return the root URL
   * @since 0.4.0
   */
  override def root(): String = SECRETS_SUPPLIER.root()

  /**
   * Returns the ArcGIS account user name.
   *
   * @return the user name
   * @since 0.4.0
   */
  override def username(): String = SECRETS_SUPPLIER.username()

  /**
   * Returns the ArcGIS account password.
   *
   * @return the password
   * @since 0.4.0
   */
  override def password(): String = SECRETS_SUPPLIER.password()

  /**
   * Returns the ArcGIS deployment root as a URI.
   *
   * @return the parsed root URI
   * @since 0.4.0
   */
  def rootURI(): Uri = uriFromString(root())

  /**
   * Returns a cached ArcGIS authentication token, requesting one if needed.
   *
   * @param duration token lifetime used when a new token is requested; defaults to 10 minutes
   * @return the cached or newly issued token
   * @since 0.4.0
   */
  def token(
             duration: Duration = Duration.ofMinutes(10)
           ): String = {

    TOKEN match {
      case Some(value) => value
      case None =>
        val tokenValue = obtainToken(duration)
        TOKEN = Some(tokenValue)
        tokenValue
    }
  }

  /**
   * Requests a new ArcGIS authentication token.
   *
   * @param duration token lifetime sent with the generate-token request
   * @return the issued token
   * @since 0.4.0
   */
  private def obtainToken(duration: Duration): String = {

    new BaseRequestHandler(
      DefaultSyncBackendFactory.buildBackend()
    ).requestToken(
      rootURI(),
      GenerateTokenParameters(
        username(),
        password(),
        "http://localhost",
        duration
      )
    )
  }
}
