package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.ArcgisIntegrationSpec
import io.github.dejarol.arcgis.spark.connector.core.http.DefaultSyncBackendFactory
import io.github.dejarol.arcgis.spark.connector.core.models.ArcgisFeature
import org.json4s.JsonAST.{JDouble, JInt, JObject, JString}

class WriteRequestHandlerIntegrationSpec
  extends ArcgisIntegrationSpec {

  describe(anInstanceOf[WriteRequestHandler]) {
    describe(SHOULD) {
      it("append features to an existing layer") {

        val token = "a2kcyKIBwki6ywtGAMyhEig..zeQn6RF5t0SjdmUt4RcUT70znyN6hWv2wvA4f8vQ_ndg4rl_37X9tOJhYHfnxWCpZ7neesD_bOGXA1omCLCADa-vL2MSTEwvkMajkHaR5qvyUnU48_mQFr-vldZeeWrjB5AGbaTngVQWtmxZ_ONZovJQgWyBuXU2W-FCLDnJfMpRDoeiksoJDkYGxK9qm8b-DCYnWK8poKWhCU4qr3-uCqAuULqBqeXv2peKbBnmX94YOXG-2IyXeBbY0KkyTVOlJhLKht_HkFcy_w.."
        val response = WriteRequestHandler(
          DefaultSyncBackendFactory.buildBackend()
        ).addFeatures(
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
