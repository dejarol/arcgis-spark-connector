package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.ConfigSpec

class WriteConfigSpec
  extends ConfigSpec {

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
      }
    }
  }
}
