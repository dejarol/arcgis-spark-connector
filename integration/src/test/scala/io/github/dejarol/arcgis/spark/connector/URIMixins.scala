package io.github.dejarol.arcgis.spark.connector

import sttp.model.Uri

/**
 * TODO
 */
trait URIMixins {

  /**
   * Converts a string to a URI
   * @param string the raw URI string
   * @return the parsed URI
   */
  protected final def uriFromString(string: String): Uri = Uri.unsafeParse(string)
}
