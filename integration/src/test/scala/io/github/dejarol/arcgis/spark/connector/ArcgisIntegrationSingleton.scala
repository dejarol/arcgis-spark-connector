package io.github.dejarol.arcgis.spark.connector

import io.github.dejarol.arcgis.spark.connector.core.http.auth.GenerateTokenParameters
import io.github.dejarol.arcgis.spark.connector.core.http.{BaseRequestHandler, DefaultSyncBackendFactory}
import sttp.model.Uri

import java.time.Duration

/**
 * TODO
 */
object ArcgisIntegrationSingleton
  extends IntegrationSecretsSupplier
    with URIMixins {

  private lazy val SECRETS_SUPPLIER: IntegrationSecretsSupplier = IntegrationSecretsSuppliers.create()
  private var TOKEN: Option[String] = None

  override def root(): String = SECRETS_SUPPLIER.root()

  override def username(): String = SECRETS_SUPPLIER.username()

  override def password(): String = SECRETS_SUPPLIER.password()

  /** TODO
   * @return
   */
  def rootURI(): Uri = uriFromString(root())

  /** TODO
   * @return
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

  /** TODO
   * @return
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
