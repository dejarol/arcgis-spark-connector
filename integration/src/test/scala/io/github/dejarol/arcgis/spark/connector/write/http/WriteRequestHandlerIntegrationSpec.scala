package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.DefaultSyncBackendFactory
import io.github.dejarol.arcgis.spark.connector.core.models.{EsriFieldType, EsriGeometryType, FeatureLayerDefinition, FeatureLayerField, SearchItemType, SpatialReference}
import io.github.dejarol.arcgis.spark.connector.{ArcgisIntegrationSingleton, ArcgisIntegrationSpec}
import org.scalatest.{BeforeAndAfterAll, BeforeAndAfterEach}

import java.time.Duration

class WriteRequestHandlerIntegrationSpec
  extends ArcgisIntegrationSpec
    with BeforeAndAfterAll
      with BeforeAndAfterEach {

  private lazy val serviceName = "writeRequestHandlerSpec"
  private lazy val username = ArcgisIntegrationSingleton.username()
  private lazy val handler = WriteRequestHandler(
    DefaultSyncBackendFactory.buildBackend(),
    ArcgisIntegrationSingleton.rootURI(),
    ArcgisIntegrationSingleton.token(Duration.ofMinutes(2)) // TODO: remove duration
  )

  /**
   * TODO
   */
  private def deleteTestFeatureService(): Unit = {

    // Delete the target item if it already exists
    Thread.sleep(2000)
    handler.maybeFeatureServiceWithTitle(serviceName).map {
      result => handler.deleteItem(username, result.id)
    }
  }

  override def beforeAll(): Unit = deleteTestFeatureService()

  override protected def beforeEach(): Unit = deleteTestFeatureService()

  override protected def afterEach(): Unit = deleteTestFeatureService()

  override protected def afterAll(): Unit = deleteTestFeatureService()

  describe(anInstanceOf[WriteRequestHandler]) {
    describe(SHOULD) {
      describe("manage") {
        it("the creation and deletion of a feature service") {

          // First assertion: the service should not exist
          handler.featureServiceExists(serviceName) shouldBe false

          // Second assertion: create the service and assert its existence
          val response = handler.createFeatureService(
            username, CreateFeatureServiceParameters(
              serviceName, 1000, Seq(FeatureServiceQueryFormat.JSON),
              Seq(FeatureServiceCapability.CREATE, FeatureServiceCapability.DELETE),
              SpatialReference.withWKID(4326)
            )
          )

          response.itemId shouldBe defined
          handler.featureServiceExists(serviceName) shouldBe true
        }

        it("the addition of a definition to an empty service") {

          // Step 1: create an empty service
          handler.featureServiceExists(serviceName) shouldBe false
          val createResponse = handler.createFeatureService(
            username, CreateFeatureServiceParameters(
              serviceName, 1000, Seq(FeatureServiceQueryFormat.JSON),
              Seq(
                FeatureServiceCapability.CREATE,
                FeatureServiceCapability.DELETE,
                FeatureServiceCapability.EDITING,
                FeatureServiceCapability.QUERY,
                FeatureServiceCapability.UPDATE
              ),
              SpatialReference.withWKID(4326)
            )
          )

          createResponse.itemId shouldBe defined
          createResponse.encodedServiceURL shouldBe defined
          handler.featureServiceExists(serviceName) shouldBe true

          // Step 2: add a definition
          val (layerId, layerName, geometryType) = (0, "points", EsriGeometryType.POINT)
          val addDefinitionResponse = handler.addDefinitionToService(
            createResponse.serviceAdminURLAsUri.get,
            FeatureServiceDefinition(
              Seq(
                FeatureLayerDefinition(
                  layerId, layerName, geometryType, SearchItemType.FEATURE_LAYER, 1000,
                  Seq(
                    FeatureLayerField("OBJECTID", EsriFieldType.OID),
                    FeatureLayerField("name", EsriFieldType.STRING),
                    FeatureLayerField("value", EsriFieldType.INTEGER)
                  ),
                  "OBJECTID",
                  //UniqueFieldDefinition("OBJECTID", isSystemMaintained = true)
                )
              )
            )
          )

          addDefinitionResponse.succeeded() shouldBe true

          // Step 3: get definition and assert the result
          val layerURI = createResponse.serviceURLAsUri.get.addPath(String.valueOf(layerId))
          val definition = handler.getFeatureLayerDefinition(layerURI)
          definition.id shouldBe layerId
          definition.name shouldBe layerName
          definition.geometryType shouldBe geometryType
          definition.fields should have size 3
        }
      }
    }
  }
}
