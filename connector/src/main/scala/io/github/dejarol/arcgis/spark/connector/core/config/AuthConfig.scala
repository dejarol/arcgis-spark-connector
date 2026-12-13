package io.github.dejarol.arcgis.spark.connector.core.config

import io.github.dejarol.arcgis.spark.connector.core.http.auth.GenerateTokenParameters
import org.apache.spark.sql.catalyst.util.CaseInsensitiveMap
import sttp.model.Uri

import java.time.Duration

/**
 * Authentication options used to request an ArcGIS generate-token response.
 *
 * @param properties configuration entries keyed by property name
 * @since 0.2.0
 */
case class AuthConfig(override protected val properties: CaseInsensitiveMap[String])
  extends BaseConfig(properties) {

  import AuthConfig._

  /**
   * Returns the ArcGIS root URL used for token generation, if set.
   *
   * @return the parsed root URI, or `None` if unset
   * @since 0.2.0
   */
  def safeRootURI: Option[Uri] = getAs[Uri](ROOT_URL, PropertyConversions.ToUri)

  /**
   * Returns the required ArcGIS root URI used for token generation.
   *
   * @return the parsed root URI
   * @since 0.4.0
   */
  def rootURI: Uri = unsafelyGetAs[Uri](ROOT_URL, PropertyConversions.ToUri)

  /**
   * Returns the account user name, if set.
   *
   * @return the user name, or `None` if unset
   * @since 0.2.0
   */
  def safeUsername: Option[String] = get(USERNAME)

  /**
   * Returns the required account user name.
   *
   * @return the configured user name
   * @since 0.4.0
   */
  def username: String = unsafelyGet(USERNAME)

  /**
   * Returns the account password, if set.
   *
   * @return the password, or `None` if unset
   * @since 0.2.0
   */
  def safePassword: Option[String] = get(PASSWORD)

  /**
   * Returns the required account password.
   *
   * @return the configured password
   * @since 0.4.0
   */
  def password: String = unsafelyGet(PASSWORD)

  /**
   * Returns the HTTP referer sent with the generate-token request.
   *
   * @return the configured referer, or `https://localhost` when unset
   * @since 0.2.0
   */
  def referer: String = getOrElse(REFERER, DEFAULT_REFERER)

  /**
   * Returns the requested token lifetime in minutes.
   *
   * @return the configured lifetime, or `60` when unset
   * @since 0.2.0
   */
  def tokenExpirationMinutes: Int = {

    getAs[Int](
      TOKEN_EXPIRATION_MINUTES,
      PropertyConversions.ToInteger,
      DEFAULT_TOKEN_EXPIRATION_MINUTES
    )
  }

  /**
   * Builds generate-token parameters when both username and password are configured.
   *
   * @return the parameters with the configured or default referer and lifetime,
   *         or `None` if either credential is missing
   * @since 0.2.0
   */
  def safeGenerateTokenParameters: Option[GenerateTokenParameters] = {

    for {
      u <- safeUsername
      p <- safePassword
    } yield GenerateTokenParameters(
      u, p, referer, Duration.ofMinutes(tokenExpirationMinutes)
    )
  }

  /**
   * Builds generate-token parameters from the required username and password.
   *
   * @return the parameters with the configured or default referer and lifetime
   * @since 0.4.0
   */
  def generateTokenParameters: GenerateTokenParameters = {

    GenerateTokenParameters(
      username, password, referer, Duration.ofMinutes(tokenExpirationMinutes)
    )
  }
}

object AuthConfig {

  /**
   * Property key for the ArcGIS root URL used for token generation.
   *
   * @since 0.2.0
   */
  final val ROOT_URL = "rootUrl"

  /**
   * Property key for the account user name.
   *
   * @since 0.2.0
   */
  final val USERNAME = "username"

  /**
   * Property key for the account password.
   *
   * @since 0.2.0
   */
  final val PASSWORD = "password"

  /**
   * Property key for the HTTP referer sent with the generate-token request.
   *
   * @since 0.2.0
   */
  final val REFERER = "referer"

  /**
   * HTTP referer used when none is configured.
   *
   * @since 0.4.0
   */
  final val DEFAULT_REFERER = "https://localhost"

  /**
   * Property key for the requested token lifetime in minutes.
   *
   * @since 0.2.0
   */
  final val TOKEN_EXPIRATION_MINUTES = "tokenExpirationMinutes"

  /**
   * Token lifetime in minutes used when none is configured.
   *
   * @since 0.4.0
   */
  final val DEFAULT_TOKEN_EXPIRATION_MINUTES = 60
}
