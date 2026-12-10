package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.ConfigSpec
import io.github.dejarol.arcgis.spark.connector.write.http.{FeatureServiceCapability, FeatureServiceQueryFormat}
import org.scalatest.OptionValues

class CreateFeatureServiceConfigSpec
  extends ConfigSpec
    with OptionValues {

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

        it("wkid") {

          emptyConfig.wkid shouldBe empty
          CreateFeatureServiceConfig(
            createSingletonCIMap(WKID_KEY, "4326")
          ).wkid.value shouldBe 4326
        }

        it("latestWKID") {

          emptyConfig.latestWKID shouldBe empty
          CreateFeatureServiceConfig(
            createSingletonCIMap(LATEST_WKID_KEY, "4326")
          ).latestWKID.value shouldBe 4326
        }

        it("spatial reference") {

          // Case 1: neither wkid nor latestWKID is defined: no spatial reference should be retrieved
          emptyConfig.spatialReference shouldBe empty

          // Case 2: only wkid
          CreateFeatureServiceConfig(
            createSingletonCIMap(WKID_KEY, "4326")
          ).spatialReference shouldBe defined

          // Case 3: only latestWkid
          CreateFeatureServiceConfig(
            createSingletonCIMap(LATEST_WKID_KEY, "4326")
          ).spatialReference shouldBe defined

          // Case 4: both are defined
          val sr = CreateFeatureServiceConfig(
            createCIMap(
              Map(
                WKID_KEY -> "4326",
                LATEST_WKID_KEY -> "10300"
              )
            )
          ).spatialReference

          sr.value.wkid.value shouldBe 4326
          sr.value.latestWkid.value shouldBe 10300
        }
      }
    }
  }
}
