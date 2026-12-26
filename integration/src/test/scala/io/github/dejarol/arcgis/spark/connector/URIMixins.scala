package io.github.dejarol.arcgis.spark.connector

import sttp.model.Uri

/**
 * Mix-in helpers that parse URI strings for tests.
 *
 * @since 0.4.0
 */
trait URIMixins {

  /**
   * Converts a string to a URI.
   *
   * @param string the raw URI string
   * @return the parsed URI
   * @since 0.4.0
   */
  protected final def uriFromString(string: String): Uri = Uri.unsafeParse(string)
}
