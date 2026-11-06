package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import io.github.dejarol.arcgis.spark.connector.core.config.PropertyConversions

class CreateFeatureServiceResponseSpec
  extends BasicSpec {

  describe(anInstanceOf[CreateFeatureServiceResponse]) {
    describe(SHOULD) {
      describe("return") {
        it("the server admin URI") {

          val maybeAdminURI = CreateFeatureServiceResponse(
            success = true,
            Some("john"),
            Some("encodedUrl"),
            Some("https://services8.arcgis.com/fcV02cQOBk5SN0G7/arcgis/rest/services/points/FeatureServer")
          ).serviceAdminURLAsUri

          maybeAdminURI shouldBe defined
          maybeAdminURI.get shouldBe PropertyConversions.ToUri(
            "https://services8.arcgis.com/fcV02cQOBk5SN0G7/arcgis/rest/admin/services/points/FeatureServer"
          )
        }
      }
    }
  }
}
