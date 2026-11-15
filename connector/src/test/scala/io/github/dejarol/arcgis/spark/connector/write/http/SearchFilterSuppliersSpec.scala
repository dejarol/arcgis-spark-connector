package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import io.github.dejarol.arcgis.spark.connector.core.models.SearchItemType

class SearchFilterSuppliersSpec
  extends BasicSpec {

  describe(`object`[SearchFilterSuppliers.type ]) {
    describe(SHOULD) {
      describe("provide concrete implementations for building search filters") {
        it("for feature services with given title") {

          val title = "theTitle"
          val actual = SearchFilterSuppliers.forItemWithTitle(title, SearchItemType.FEATURE_SERVICE).get()
          actual shouldBe "title:\"%s\" AND type:\"%s\"".format(title, "Feature Service")
        }
      }
    }
  }
}
