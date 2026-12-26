package io.github.dejarol.arcgis.spark.connector.write.http

/**
 * Error payload returned when adding a definition to a feature service fails.
 *
 * @param code    optional ArcGIS error code
 * @param message optional error message
 * @param details optional additional error details
 * @since 0.4.0
 */
case class AddDefinitionToServiceError(
                                        code: Option[Int],
                                        message: Option[String],
                                        details: Option[Seq[String]]
                                      )

/**
 * Body of an ArcGIS add-to-definition response.
 *
 * @param success optional flag indicating whether the definition was added
 * @param error   optional error returned when the request failed
 * @since 0.4.0
 */
case class AddDefinitionToServiceResponse(
                                           success: Option[Boolean],
                                           error: Option[AddDefinitionToServiceError]
                                         ) {

  /**
   * Reports whether the add-to-definition request succeeded.
   *
   * @return `true` if `success` is `Some(true)`, otherwise `false`
   * @since 0.4.0
   */
  def succeeded(): Boolean = success.getOrElse(false)

  /**
   * Reports whether the add-to-definition request failed.
   *
   * @return `true` unless `success` is `Some(false)`
   * @since 0.4.0
   */
  def failed(): Boolean = success.getOrElse(true)
}
