package io.github.dejarol.arcgis.spark.connector.core.models

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import org.scalatest.OptionValues

class SpatialReferenceSpec
  extends BasicSpec
    with OptionValues {

  describe(`object`[SpatialReference]) {
    describe(SHOULD) {
      describe("create an instance") {
        it("with just wkid") {

          val sr = SpatialReference.withWKID(4326)
          sr.wkid.value shouldBe 4326
          sr.latestWkid shouldBe empty
        }
      }
    }
  }
}
