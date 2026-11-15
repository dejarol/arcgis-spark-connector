package io.github.dejarol.arcgis.spark.connector.write.http

/** TODO
 * @param code
 * @param message
 * @param details
 */
case class AddDefinitionToServiceError(
                                        code: Option[Int],
                                        message: Option[String],
                                        details: Option[Seq[String]]
                                      )

/**
 * TODO
 * @param success
 * @param error
 */
case class AddDefinitionToServiceResponse(
                                           success: Option[Boolean],
                                           error: Option[AddDefinitionToServiceError]
                                         ) {

  /** TODO
   * @return
   */
  def succeeded(): Boolean = success.getOrElse(false)
}
