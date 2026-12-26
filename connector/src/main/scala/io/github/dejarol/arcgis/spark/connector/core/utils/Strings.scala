package io.github.dejarol.arcgis.spark.connector.core.utils

import org.apache.spark.unsafe.types.UTF8String

import java.nio.charset.StandardCharsets

/**
 * Helpers for wrapping strings with quotes and parentheses.
 *
 * @since 0.3.0
 */
object Strings {

  /**
   * Wraps a string in single quotes.
   *
   * @param s string to wrap
   * @return `s` enclosed in single quotes
   * @since 0.3.0
   */
  def withSingleQuote(s: String): String = f"'$s'"

  /**
   * Wraps a string in double quotes.
   *
   * @param s string to wrap
   * @return `s` enclosed in double quotes
   * @since 0.4.0
   */
  def withDoubleQuote(s: String): String = String.format("\"%s\"", s)

  /**
   * Wraps a string in parentheses.
   *
   * @param s string to wrap
   * @return `s` enclosed in parentheses
   * @since 0.3.0
   */
  def withParenthesis(s: String): String = f"($s)"

  /**
   * Converts a Spark UTF-8 string to a Java string.
   *
   * @param s UTF-8 encoded string to convert
   * @return the decoded Java string
   * @since 0.4.0
   */
  def fromUTF8String(s: UTF8String): String = {

    new String(
      s.getBytes,
      StandardCharsets.UTF_8
    )
  }
}
