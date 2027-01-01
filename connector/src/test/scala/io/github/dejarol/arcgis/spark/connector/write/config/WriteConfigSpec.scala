package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.ConfigSpec
import org.scalatest.OptionValues

class WriteConfigSpec
  extends ConfigSpec
    with OptionValues {

  private lazy val emptyConfig = WriteConfig(EMPTY_CIMAP)

  describe(anInstanceOf[WriteConfig]) {
    describe(SHOULD) {
      describe("retrieve") {
        it("the batch size") {

          // Empty config: default is expected
          emptyConfig.batchSize shouldBe WriteConfig.BATCH_SIZE_DEFAULT

          // Non-empty config: the provided value is expected
          WriteConfig(
            createSingletonCIMap(
              WriteConfig.BATCH_SIZE_KEY, "10"
            )
          ).batchSize shouldBe 10
        }

        it("the geometry config") {

          // Empty config: no value is expected
          emptyConfig.geometryConfig shouldBe empty

          // Non-empty config: we expect geometry config to be empty
          // (no suitable values were provided)
          WriteConfig(
            createSingletonCIMap(
              WriteConfig.BATCH_SIZE_KEY, "10"
            )
          ).geometryConfig shouldBe empty

          // Non-empty config with suitable values: we expect geometry config to be non-empty
          val geometryConfig = WriteConfig(
            createSingletonCIMap(
              WriteConfig.GEOMETRY_PROPERTIES_PREFIX + "x", "longitude"
            )
          ).geometryConfig

          geometryConfig shouldNot be (empty)
        }
      }
    }
  }
}
