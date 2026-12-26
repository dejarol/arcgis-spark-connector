package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.http.DefaultSyncBackendFactory
import io.github.dejarol.arcgis.spark.connector.core.models.{EsriFieldType, EsriGeometryType, FeatureLayerDefinition, FeatureLayerField, SearchItemType, SpatialReference}
import io.github.dejarol.arcgis.spark.connector.{ArcgisFeatureFactoryMixins, ArcgisIntegrationSingleton, ArcgisIntegrationSpec}
import org.scalatest.{BeforeAndAfterAll, BeforeAndAfterEach}

import java.time.{Duration, Instant}

class WriteRequestHandlerIntegrationSpec
  extends ArcgisIntegrationSpec
    with ArcgisFeatureFactoryMixins
    with BeforeAndAfterAll
    with BeforeAndAfterEach {

  private lazy val serviceName = this.getClass.getSimpleName
  private lazy val username = ArcgisIntegrationSingleton.username()
  private lazy val writeHandler = WriteRequestHandler(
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
    writeHandler.maybeFeatureServiceWithTitle(serviceName).map {
      result => writeHandler.deleteItem(username, result.id)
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
          writeHandler.featureServiceExists(serviceName) shouldBe false

          // Second assertion: create the service and assert its existence
          val response = writeHandler.createFeatureService(
            username, CreateFeatureServiceParameters
              .build(serviceName)
              .withSpatialReference(SpatialReference.withWKID(4326))
              .build()
          )

          response.itemId shouldBe defined
          writeHandler.featureServiceExists(serviceName) shouldBe true
        }

        it("the addition of a definition to an empty service") {

          // Step 1: create an empty service
          writeHandler.featureServiceExists(serviceName) shouldBe false
          val createResponse = writeHandler.createFeatureService(
            username, CreateFeatureServiceParameters
              .build(serviceName)
              .withSpatialReference(SpatialReference.withWKID(4326))
              .build()
          )

          createResponse.itemId shouldBe defined
          createResponse.encodedServiceURL shouldBe defined
          writeHandler.featureServiceExists(serviceName) shouldBe true

          // Step 2: add a definition
          val (layerId, layerName, geometryType) = (0, "points", EsriGeometryType.POINT)
          val addDefinitionResponse = writeHandler.addDefinitionToService(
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
                  "OBJECTID"
                )
              )
            )
          )

          addDefinitionResponse.succeeded() shouldBe true

          // Step 3: get definition and assert the result
          val layerURI = createResponse.serviceURLAsUri.get.addPath(String.valueOf(layerId))
          val definition = writeHandler.getFeatureLayerDefinition(layerURI)
          definition.id shouldBe layerId
          definition.name shouldBe layerName
          definition.geometryType shouldBe geometryType
          definition.fields should have size 3
        }

        it("the insertion of some features into a feature service") {

          // Step 1: create the empty service
          val createResponse = writeHandler.createFeatureService(
            username,
            CreateFeatureServiceParameters
              .build(serviceName)
              .withSpatialReference(SpatialReference.withWKID(4326))
              .build()
          )

          writeHandler.featureServiceExists(serviceName) shouldBe true

          // Step 2: add the definition
          val (layerId, layerName, geometryType) = (0, "stores", EsriGeometryType.POINT)
          val addDefinitionResponse = writeHandler.addDefinitionToService(
            createResponse.serviceAdminURLAsUri.get,
            FeatureServiceDefinition(
              Seq(
                FeatureLayerDefinition(
                  layerId, layerName, geometryType, SearchItemType.FEATURE_LAYER, 1000,
                  Seq(
                    FeatureLayerField("OBJECTID", EsriFieldType.OID),
                    FeatureLayerField("id", EsriFieldType.STRING),
                    FeatureLayerField("name", EsriFieldType.STRING),
                    FeatureLayerField("value", EsriFieldType.INTEGER),
                    FeatureLayerField("opened", EsriFieldType.DATE)
                  ),
                  "OBJECTID"
                )
              )
            )
          )
          addDefinitionResponse.succeeded() shouldBe true

          // Step 3: add features
          val layerURI = createResponse.serviceURLAsUri.get.addPath(String.valueOf(layerId))
          val response = writeHandler.addFeatures(
            layerURI, Seq(
              pointFeature(
                Map(
                  "id" -> jString("500-001"),
                  "name" -> jString("The first store"),
                  "value" -> jInt(500),
                  "opened" -> jLong(Instant.now().toEpochMilli)
                ),
                12.34,
                56.78
              )
            )
          )

          response.allSucceeded() shouldBe true
        }
      }
    }
  }
}
