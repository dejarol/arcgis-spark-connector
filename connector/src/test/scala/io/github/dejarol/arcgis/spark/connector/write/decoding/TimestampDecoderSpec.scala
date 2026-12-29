package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec
import org.json4s.JsonAST.JLong

import java.time.{LocalDate, LocalTime, ZoneOffset}

class TimestampDecoderSpec
  extends BasicSpec {

  describe(anInstanceOf[TimestampDecoder]) {
    describe(SHOULD) {
      describe("decode") {
        it("microseconds since epoch to JSON longs representing milliseconds") {

          val instant = LocalDate.of(2024, 1, 1)
            .atTime(LocalTime.MIDNIGHT)
            .atOffset(ZoneOffset.UTC)
            .toInstant

          val micros: Long = instant.getEpochSecond * 1000000L + instant.getNano / 1000
          val expectedMillis = instant.toEpochMilli

          val value = new TimestampDecoder().decode(micros)
          value shouldBe a [JLong]
          value.asInstanceOf[JLong].num shouldBe expectedMillis
        }
      }
    }
  }
}
