package io.github.dejarol.arcgis.spark.connector

import io.github.dejarol.arcgis.spark.connector.core.http.auth.GenerateTokenParameters
import io.github.dejarol.arcgis.spark.connector.core.http.{BaseRequestHandler, DefaultSyncBackendFactory}

import java.time.Duration

/**
 * TODO
 */
object ArcgisSingletonToken
  extends URIMixins {

  private lazy val SECRETS_SUPPLIER: IntegrationSecretsSupplier = IntegrationSecretsSuppliers.create()
  private var TOKEN: Option[String] = None

  /** TODO
   * @return
   */
  def tokenValue(): String = {

    TOKEN match {
      case Some(value) => value
      case None =>
        val tokenValue = obtainToken()
        TOKEN = Some(tokenValue)
        tokenValue
    }
  }

  /** TODO
   * @return
   */
  private def obtainToken(): String = {

    new BaseRequestHandler(
      DefaultSyncBackendFactory.buildBackend()
    ).requestToken(
      uriFromString(SECRETS_SUPPLIER.root()),
      GenerateTokenParameters(
        SECRETS_SUPPLIER.username(),
        SECRETS_SUPPLIER.password(),
        "http://localhost",
        Duration.ofMinutes(60)
      )
    )
  }
}
