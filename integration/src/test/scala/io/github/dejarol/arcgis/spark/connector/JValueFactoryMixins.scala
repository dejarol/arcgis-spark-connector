package io.github.dejarol.arcgis.spark.connector

import org.json4s.JsonAST.{JDouble, JInt, JObject, JString, JValue, JLong}

/**
 * Mix-in helpers that build JSON4s AST values for tests.
 *
 * @since 0.4.0
 */
trait JValueFactoryMixins {

  /**
   * Builds a JSON object from a map of field names to values.
   *
   * @param attributes object fields keyed by name
   * @return a JSON4s object containing those fields
   * @since 0.4.0
   */
  protected final def jObject(
                               attributes: Map[String, JValue]
                             ): JObject = {

    JObject(
      attributes.toSeq: _*
    )
  }

  /**
   * Wraps a string as a JSON4s string value.
   *
   * @param s string to wrap
   * @return a JSON4s string
   * @since 0.4.0
   */
  protected final def jString(s: String): JString = JString(s)

  /**
   * Wraps an integer as a JSON4s integer value.
   *
   * @param i integer to wrap
   * @return a JSON4s integer
   * @since 0.4.0
   */
  protected final def jInt(i: Int): JInt = JInt(i)

  /**
   * Wraps a long as a JSON4s long value.
   *
   * @param l long to wrap
   * @return a JSON4s long
   * @since 0.4.0
   */
  protected final def jLong(l: Long): JLong = JLong(l)

  /**
   * Wraps a double as a JSON4s double value.
   *
   * @param d double to wrap
   * @return a JSON4s double
   * @since 0.4.0
   */
  protected final def jDouble(d: Double): JDouble = JDouble(d)
}
