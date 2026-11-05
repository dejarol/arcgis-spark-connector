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
   * TODO
   * @param s
   * @return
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
   * TODO
   * @param s
   * @return
   */
  def fromUTF8String(s: UTF8String): String = {

    new String(
      s.getBytes,
      StandardCharsets.UTF_8
    )
  }
}
