package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import org.json4s.JsonAST.JLong

import java.time.{LocalDate, LocalTime, ZoneOffset}

class DateDecoderSpec
  extends BasicSpec {

  describe(anInstanceOf[DateDecoder]) {
    describe(SHOULD) {
      describe("decode") {
        it("epoch days to JSON longs representing UTC midnight milliseconds") {

          val date = LocalDate.of(2024, 1, 1)
          val expectedMillis = date
            .atTime(LocalTime.MIDNIGHT)
            .atOffset(ZoneOffset.UTC)
            .toInstant
            .toEpochMilli

          val value = new DateDecoder().decode(date.toEpochDay.toInt)

          value shouldBe a [JLong]
          value.asInstanceOf[JLong].num shouldBe expectedMillis
        }
      }
    }
  }
}
