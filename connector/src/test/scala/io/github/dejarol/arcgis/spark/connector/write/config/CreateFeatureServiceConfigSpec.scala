package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.ConfigSpec
import io.github.dejarol.arcgis.spark.connector.write.http.{FeatureServiceCapability, FeatureServiceQueryFormat}

class CreateFeatureServiceConfigSpec
  extends ConfigSpec {

  import CreateFeatureServiceConfig._

  private lazy val emptyConfig = CreateFeatureServiceConfig(EMPTY_CIMAP)

  describe(anInstanceOf[CreateFeatureServiceConfig]) {
    describe(SHOULD) {
      describe("retrieve") {
        it("max record count") {

          emptyConfig.maxRecordCount shouldBe MAX_RECORD_COUNT_DEFAULT
          CreateFeatureServiceConfig(
            createSingletonCIMap(MAX_RECORD_COUNT_KEY, "10")
          ).maxRecordCount shouldBe 10
        }

        it("supported query formats") {

          emptyConfig.supportedQueryFormats should contain theSameElementsAs SUPPORTED_QUERY_FORMATS_DEFAULT
          CreateFeatureServiceConfig(
            createSingletonCIMap(SUPPORTED_QUERY_FORMATS_KEY, "json,pbf")
          ).supportedQueryFormats should contain theSameElementsAs Seq(
            FeatureServiceQueryFormat.JSON,
            FeatureServiceQueryFormat.PBF
          )
        }

        it("capabilities") {

          emptyConfig.capabilities should contain theSameElementsAs CAPABILITIES_DEFAULT
          CreateFeatureServiceConfig(
            createSingletonCIMap(CAPABILITIES_KEY, "create, update")
          ).capabilities should contain theSameElementsAs Seq(
            FeatureServiceCapability.CREATE,
            FeatureServiceCapability.UPDATE
          )
        }
      }
    }
  }
}
