package io.github.dejarol.arcgis.spark.connector.write.http

import io.github.dejarol.arcgis.spark.connector.core.BasicSpec

class SearchResponseSpec
  extends BasicSpec {

  /** TODO
   * @param items
   * @param title
   * @param expected
   */
  private def assertItemExistence(
                                   items: Seq[SearchResponseResult],
                                   title: String,
                                   expected: Boolean
                                 ): Unit = {

    SearchResponse(items)
      .existsResultWithTitle(title) shouldBe expected
  }

  describe(anInstanceOf[SearchResponse]) {
    describe(SHOULD) {
      it("evaluate if a result with given title exists") {

        val title = "anyTitle"
        val matchingResult = SearchResponseResult("theId", "theName", title, "theUrl")
        val unmatchingResult = SearchResponseResult("theId", "theName", "anotherTitle", "theUrl")

        // We expect to have true when an item with given title exists
        assertItemExistence(Seq.empty, title, expected = false)
        assertItemExistence(Seq(unmatchingResult), title, expected = false)
        assertItemExistence(Seq(matchingResult), title, expected = true)
        assertItemExistence(Seq(unmatchingResult, matchingResult), title, expected = true)
      }
    }
  }
}
