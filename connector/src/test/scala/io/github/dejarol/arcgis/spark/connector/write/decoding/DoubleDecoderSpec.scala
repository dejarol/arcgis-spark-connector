package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import org.json4s.JsonAST.JDouble

class DoubleDecoderSpec
  extends BasicSpec {

  describe(anInstanceOf[DoubleDecoder]) {
    describe(SHOULD) {
      describe("decode") {
        it("doubles to JSON doubles") {

          val value = new DoubleDecoder().decode(1.23)

          value shouldBe a [JDouble]
          value.asInstanceOf[JDouble].num shouldBe 1.23
        }
      }
    }
  }
}
