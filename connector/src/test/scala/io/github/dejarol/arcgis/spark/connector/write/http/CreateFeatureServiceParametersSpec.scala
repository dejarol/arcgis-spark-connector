package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import io.github.dejarol.arcgis.spark.connector.core.models.SpatialReference
import org.scalatest.OptionValues

class CreateFeatureServiceParametersSpec
  extends BasicSpec
    with OptionValues {

  describe(`object`[CreateFeatureServiceParameters.type]) {
    describe(SHOULD) {
      describe("build") {
        it("parameters with default attribute values") {

          val parameters = CreateFeatureServiceParameters.build("cities").build()

          parameters.name shouldBe "cities"
          parameters.maxRecordCount shouldBe 1000
          parameters.supportedQueryFormats shouldBe "JSON"
          parameters.capabilities shouldBe "Create,Update,Delete,Query,Editing"
          parameters.spatialReference shouldBe empty
        }

        it("parameters with every optional attribute set") {

          val spatialReference = SpatialReference.withWKID(4326)
          val parameters = CreateFeatureServiceParameters
            .build("cities")
            .withMaxRecordCount(250)
            .withSupportedQueryFormats(FeatureServiceQueryFormat.JSON, FeatureServiceQueryFormat.PBF)
            .withCapabilities(FeatureServiceCapability.CREATE, FeatureServiceCapability.QUERY)
            .withSpatialReference(spatialReference)
            .build()

          parameters.name shouldBe "cities"
          parameters.maxRecordCount shouldBe 250
          parameters.supportedQueryFormats shouldBe "JSON,PBF"
          parameters.capabilities shouldBe "Create,Query"
          parameters.spatialReference.value shouldBe spatialReference
        }
      }
    }
  }
}
