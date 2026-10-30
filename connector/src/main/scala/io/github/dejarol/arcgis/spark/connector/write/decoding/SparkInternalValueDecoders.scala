package io.github.dejarol.arcgis.spark.connector.write.decoding

import io.github.dejarol.arcgis.spark.connector.core.utils.Strings
import org.apache.spark.unsafe.types.UTF8String
import org.json4s.{JDouble, JInt, JLong, JString, JValue}

import java.time.temporal.ChronoUnit
import java.time.{Instant, LocalDate, LocalTime, ZoneOffset}

/**
 * TODO
 */
object UTF8StringDecoder
  extends SparkInternalValueDecoder {

  override def decode(value: Object): JValue = {

    JString(
      Strings.fromUTF8String(
        value.asInstanceOf[UTF8String]
      )
    )
  }
}

/**
 * TODO
 */
object IntDecoder
  extends SparkInternalValueDecoder {

  override def decode(value: Object): JValue = {

    JInt(value.asInstanceOf[Int])
  }
}

object DoubleDecoder extends SparkInternalValueDecoder {

  override def decode(value: Object): JValue = {

    JDouble(value.asInstanceOf[Double])
  }
}

object DateDecoder
  extends SparkInternalValueDecoder {

  override def decode(value: Object): JValue = {

    val offsetDT = LocalDate.ofEpochDay(value.asInstanceOf[Int])
      .atTime(LocalTime.MIDNIGHT)
      .atOffset(ZoneOffset.UTC)

    JLong(offsetDT.toInstant.toEpochMilli)
  }
}

object TimestampDecoder
  extends SparkInternalValueDecoder {

  override def decode(value: Object): JValue = {

    val offsetDT = Instant.EPOCH.plus(
      value.asInstanceOf[Long], ChronoUnit.MICROS
    ).atOffset(ZoneOffset.UTC)

    JLong(offsetDT.toInstant.toEpochMilli)
  }
}