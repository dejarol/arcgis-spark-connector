package io.github.dejarol.arcgis.spark.connector.write.http

/**
 * Error returned when adding a single feature fails.
 *
 * @param code        ArcGIS error code
 * @param description error description
 * @since 0.4.0
 */
case class AddResultError(
                           code: Int,
                           description: String
                         )

/**
 * Outcome of adding one feature to a feature layer.
 *
 * @param success  whether the feature was added
 * @param objectId optional object ID assigned to the added feature
 * @param error    optional error returned when the add failed
 * @since 0.4.0
 */
case class AddResult(
                      success: Boolean,
                      objectId: Option[Int],
                      error: Option[AddResultError]
                    )

/**
 * Body of an ArcGIS add-features response.
 *
 * @param addResults per-feature outcomes of the add-features request
 * @since 0.4.0
 */
case class AddFeaturesResponse(addResults: Seq[AddResult]) {

  /**
   * TODO
   * @return
   */
  def successes: Seq[AddResult] = addResults.filter(_.success)

  /**
   * TODO
   * @return
   */
  def failures: Seq[AddResult] = addResults.filterNot(_.success)

  /**
   * TODO
   * @return
   */
  def allSucceeded(): Boolean = addResults.forall(_.success)

  /**
   * TODO
   * @return
   */
  def allFailed(): Boolean = addResults.forall {
    result => !result.success
  }
}
