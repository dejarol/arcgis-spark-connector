package io.github.dejarol.arcgis.spark.connector

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec

import java.util.Properties
import scala.io.Source

/**
 * Base suite for integration tests that communicate with an ArcGIS deployment.
 *
 * Provides shared credentials, authentication and integration-test configuration.
 */
trait ArcgisIntegrationSpec
  extends BasicSpec
    with URIMixins {

  import ArcgisIntegrationSpec._

  protected final lazy val polygonLayerUri = uriFromString(
    INTEGRATION_PROPERTIES.getProperty("ci.arcgis.test.polygonLayer.layerUri")
  )
  protected final lazy val pointLayerUri = uriFromString(
    INTEGRATION_PROPERTIES.getProperty("ci.arcgis.test.pointLayerWithDate.layerUri")
  )
}

object ArcgisIntegrationSpec {

  lazy val SECRETS_SUPPLIER: IntegrationSecretsSupplier = IntegrationSecretsSuppliers.create()
  lazy val INTEGRATION_PROPERTIES: Properties = readIntegrationProperties()

  /**
   * Loads the shared integration-test configuration from the classpath.
   *
   * @return the loaded integration-test properties
   */
  private def readIntegrationProperties(): Properties = {

   val props = new Properties()
   props.load(Source.fromResource("integration.properties").reader())
   props
  }
}