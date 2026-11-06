package io.github.dejarol.arcgis.spark.connector.core.http

import io.github.dejarol.arcgis.spark.connector.ArcgisIntegrationSpec
import io.github.dejarol.arcgis.spark.connector.core.models.EsriGeometryType

class BaseRequestHandlerIntegrationSpec
  extends ArcgisIntegrationSpec {

  private lazy val handler = new BaseRequestHandler(
    DefaultSyncBackendFactory.buildBackend()
  )

  describe(anInstanceOf[BaseRequestHandler]) {
    describe(SHOULD) {
      describe("get feature layer fields and geometry") {
        it("when outFields is not set") {

          val definition = handler.getFeatureLayerDefinition(polygonLayerUri, None, None)

          definition.fields shouldNot be (empty)
          definition.geometryType shouldEqual EsriGeometryType.POLYGON
        }

        it("when outFields is set") {

          val outFields = Seq("geoid", "name")
          val definition = handler.getFeatureLayerDefinition(polygonLayerUri, None, Some(outFields))

          definition.fields should have size outFields.size
          definition.fields.map(_.name.toLowerCase) should contain theSameElementsInOrderAs outFields
          definition.geometryType shouldEqual EsriGeometryType.POLYGON
        }
      }
    }
  }
}
