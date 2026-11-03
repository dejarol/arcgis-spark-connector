package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.{ArcgisIntegrationSpec, ArcgisSingletonToken}
import io.github.dejarol.arcgis.spark.connector.core.http.DefaultSyncBackendFactory
import io.github.dejarol.arcgis.spark.connector.core.models.{ArcgisFeature, EsriFieldType, EsriGeometryType, FeatureLayerField, SpatialReference}
import org.json4s.JsonAST.{JDouble, JInt, JObject, JString}

class WriteRequestHandlerIntegrationSpec
  extends ArcgisIntegrationSpec {

  private lazy val token = ArcgisSingletonToken.tokenValue()
  private lazy val handler = WriteRequestHandler(
    DefaultSyncBackendFactory.buildBackend()
  )

  describe(anInstanceOf[WriteRequestHandler]) {
    describe(SHOULD) {
      it("create a feature service") {

        val response = handler.createFeatureService(
          uriFromString("https://dejarol.maps.arcgis.com/sharing/rest"),
          "carloni.luca91",
          token,
          CreateFeatureServiceParameters(
            "aPointService",
            2000,
            "JSON, PBF",
            "Create,Delete,Query,Update,Editing",
            SpatialReference(wkid = Some(4326), latestWkid = None)
          )
        )

        println(response)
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
