package io.github.dejarol.arcgis.spark.connector.write.config

import io.github.dejarol.arcgis.spark.connector.core.ConfigSpec
import org.scalatest.OptionValues

class GeometryConfigSpec
  extends ConfigSpec
    with OptionValues {

  private lazy val emptyConfig = GeometryConfig(EMPTY_CIMAP)

  describe(anInstanceOf[GeometryConfig]) {
    describe(SHOULD) {
      describe("retrieve") {
        it("wkid") {

          // Empty config: no value is expected
          emptyConfig.wkid shouldBe empty

          // Non-empty config: the provided value is expected
          GeometryConfig(
            createSingletonCIMap(
              GeometryConfig.SPATIAL_REFERENCE_KEY + GeometryConfig.WKID_KEY, "4326"
            )
          ).wkid.value shouldBe 4326
        }

        it("latestWKID") {

          // Empty config: no value is expected
          emptyConfig.latestWKID shouldBe empty

          // Non-empty config: the provided value is expected
          GeometryConfig(
            createSingletonCIMap(
              GeometryConfig.SPATIAL_REFERENCE_KEY + GeometryConfig.LATEST_WKID_KEY, "4326"
            )
          ).latestWKID.value shouldBe 4326
        }

        it("the geometry column name") {

          // Empty config: no value is expected
          emptyConfig.geometryColumnName shouldBe empty

          // Non-empty config: the provided value is expected
          GeometryConfig(
            createSingletonCIMap(
              GeometryConfig.GEOMETRY_COLUMN_NAME_KEY, "shape"
            )
          ).geometryColumnName.value shouldBe "shape"
        }

        it("the x column name") {

          // Empty config: no value is expected
          emptyConfig.xColumnName() shouldBe empty

          // Non-empty config: the provided value is expected
          GeometryConfig(
            createSingletonCIMap(
              GeometryConfig.X_KEY, "longitude"
            )
          ).xColumnName().value shouldBe "longitude"
        }

        it("the y column name") {

          // Empty config: no value is expected
          emptyConfig.yColumnName() shouldBe empty

          // Non-empty config: the provided value is expected
          GeometryConfig(
            createSingletonCIMap(
              GeometryConfig.Y_KEY, "latitude"
            )
          ).yColumnName().value shouldBe "latitude"
        }
      }
    }
  }
}
