package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.{ArcgisIntegrationSingleton, ArcgisIntegrationSpec}
import io.github.dejarol.arcgis.spark.connector.core.http.DefaultSyncBackendFactory
import io.github.dejarol.arcgis.spark.connector.core.models.{ArcgisFeature, EsriFieldType, EsriGeometryType, FeatureLayerField, SpatialReference}
import org.json4s.JsonAST.{JDouble, JInt, JObject, JString}

class WriteRequestHandlerIntegrationSpec
  extends ArcgisIntegrationSpec {

  private lazy val (rootURI, username, token) = (
    ArcgisIntegrationSingleton.rootURI(),
    ArcgisIntegrationSingleton.username(),
    ArcgisIntegrationSingleton.token()
  )
  private lazy val handler = WriteRequestHandler(
    DefaultSyncBackendFactory.buildBackend()
  )

  describe(anInstanceOf[WriteRequestHandler]) {
    describe(SHOULD) {
      it("manage the lifecycle of a feature service") {

        // First assertion: the service should not exist
        val serviceName = "aFirstService"
        handler.featureServiceExists(
          rootURI, token, serviceName
        ) shouldBe false

        // Second assertion: create the service and assert its existence
        handler.createFeatureService(
          rootURI, username, token, CreateFeatureServiceParameters(
            serviceName, 1000, Seq(FeatureServiceQueryFormat.JSON),
            Seq(FeatureServiceCapability.CREATE, FeatureServiceCapability.DELETE),
            SpatialReference.withWKID(4326)
          )
        )

        handler.featureServiceExists(
          rootURI, token, serviceName
        ) shouldBe true

        // Third assertion: delete the service and assert that it doesn't exist anymore
      }

      ignore("add a definition to an existing service") {

        val response = handler.addDefinitionToService(
          uriFromString("https://services8.arcgis.com/fcV02cQOBk5SN0G7/arcgis/rest/admin/services/myFirstService/FeatureServer"),
          token,
          FeatureServiceDefinition(
            Seq(
              FeatureLayerDefinition(
                0,
                "myFirstLayer",
                EsriGeometryType.POINT,
                Seq(
                  FeatureLayerField("OBJECTID", EsriFieldType.OID),
                  FeatureLayerField("name", EsriFieldType.STRING),
                  FeatureLayerField("value", EsriFieldType.DOUBLE)
                )
              )
            )
          )
        )

        println(response)
      }

      ignore("append features to an existing layer") {

        val response = handler.addFeatures(
          uriFromString("https://services8.arcgis.com/fcV02cQOBk5SN0G7/ArcGIS/rest/services/points/FeatureServer/0"),
          token,
          Seq(
            ArcgisFeature(
              Map(
                "row_id" -> JString("hello"),
                "name" -> JString("john"),
              ),
              Some(
                JObject(
                  ("x", JDouble(23.0)),
                  ("y", JDouble(23.0)),
                  ("spatialReference", JObject(("wkid", JInt(4326))))
                )
              )
            )
          )
        )

        println(response)
      }
    }
  }
}
