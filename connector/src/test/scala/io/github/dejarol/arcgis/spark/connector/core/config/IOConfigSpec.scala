package io.github.dejarol.arcgis.spark.connector.core.config

import io.github.dejarol.arcgis.spark.connector.core.ConfigSpec
import io.github.dejarol.arcgis.spark.connector.core.http.{DefaultSyncBackendFactory, DisabledCertValidationBackendFactory}
import io.github.dejarol.arcgis.spark.connector.read.config.ReadConfig
import sttp.model.Uri

class IOConfigSpec
  extends ConfigSpec {

  import ConfigSpec._

  private val emptyConfig = new IOConfig(EMPTY_CIMAP)

  describe(anInstanceOf[IOConfig]) {
    describe(SHOULD) {
      describe("retrieve") {
        it("the layerUri") {

          // [1.1] Empty config
          a[NoSuchPropertyException] shouldBe thrownBy {
            emptyConfig.layerUri
          }

          // [1.2] Config with 'layerUri' option
          val value = "http://localhost:6080/arcgis/rest/services/ServiceName/MapServer/0"
          val configWithLayerUriOption = ReadConfig(
            createSingletonCIMap(IOConfig.LAYER_URI_KEY, value)
          )
          configWithLayerUriOption.layerUri shouldBe Uri.unsafeParse(value)

          // [1.3] Config with 'path' option
          val configWithPathOption = ReadConfig(
            createSingletonCIMap("path", value)
          )

          configWithPathOption.layerUri shouldBe Uri.unsafeParse(value)
        }

        it("the backend factory") {

          // [1] Default: option is missing
          emptyConfig.backendFactory shouldBe a[DefaultSyncBackendFactory.type]

          // [2] options is set to false
          ReadConfig(
            createCIMap(
              Map(
                IOConfig.DISABLE_CERT_VALIDATION -> "false"
              )
            )
          ).backendFactory shouldBe a[DefaultSyncBackendFactory.type]

          // [3] option is set to true
          ReadConfig(
            createCIMap(
              Map(
                IOConfig.DISABLE_CERT_VALIDATION -> "true"
              )
            )
          ).backendFactory shouldBe a[DisabledCertValidationBackendFactory.type]
        }

        it("auth options") {

          emptyConfig.authConfig shouldBe empty

          val authConfig = ReadConfig(
            createCIMap(
              Map(
                IOConfig.AUTH_PREFIX + "k1" -> "v1",
                "k2" -> "v2"
              )
            )
          ).authConfig

          authConfig shouldNot be(empty)
          authConfig should contain key "k1"
          authConfig shouldNot contain key "k2"
        }
      }
    }
  }
}
