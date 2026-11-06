package io.github.dejarol.arcgis.spark.connector.core.config

import io.github.dejarol.arcgis.spark.connector.core.ConfigSpec
import org.scalatest.OptionValues

import java.time.Duration

class AuthConfigSpec
  extends ConfigSpec
    with OptionValues {

  private lazy val emptyConfig = AuthConfig(EMPTY_CIMAP)
  private lazy val (url, username, password, referer) = ("https://www.arcgis.com", "admin", "pw", "ref")

  describe(anInstanceOf[AuthConfig]) {
    describe(SHOULD) {
      describe("retrieve") {
        it("the root url") {

          // Empty config
          emptyConfig.safeRootURI shouldBe empty
          a[NoSuchPropertyException] shouldBe thrownBy {
            emptyConfig.rootURI
          }

          // Non-empty config
          val nonEmptyConfig = AuthConfig(
            createSingletonCIMap(AuthConfig.ROOT_URL, url)
          )

          val expected = PropertyConversions.ToUri(url)
          nonEmptyConfig.safeRootURI.value shouldBe expected
          nonEmptyConfig.rootURI shouldBe expected
        }

        it("the username") {

          // Empty config
          emptyConfig.safeUsername shouldBe empty
          a[NoSuchPropertyException] shouldBe thrownBy {
            emptyConfig.username
          }

          // Non-empty config
          val nonEmptyConfig = AuthConfig(
            createSingletonCIMap(AuthConfig.USERNAME, username)
          )

          nonEmptyConfig.safeUsername.value shouldBe username
          nonEmptyConfig.username shouldBe username
        }

        it("the password") {

          // Empty config
          emptyConfig.safePassword shouldBe empty
          a[NoSuchPropertyException] shouldBe thrownBy {
            emptyConfig.password
          }

          // Non-empty config
          val nonEmptyConfig = AuthConfig(
            createSingletonCIMap(AuthConfig.PASSWORD, password)
          )

          nonEmptyConfig.safePassword.value shouldBe password
          nonEmptyConfig.password shouldBe password
        }

        it("the referer") {

          emptyConfig.referer shouldBe AuthConfig.DEFAULT_REFERER
          AuthConfig(
            createSingletonCIMap(AuthConfig.REFERER, referer)
          ).referer shouldBe referer
        }

        it("the token expiration") {

          emptyConfig.tokenExpirationMinutes shouldBe AuthConfig.DEFAULT_TOKEN_EXPIRATION_MINUTES
          AuthConfig(
            createSingletonCIMap(AuthConfig.TOKEN_EXPIRATION_MINUTES, "5")
          ).tokenExpirationMinutes shouldBe 5
        }

        describe("parameters for requesting a token") {
          it("when not all parameters are defined") {

            // Empty config: no object should be returned
            emptyConfig.safeGenerateTokenParameters shouldBe empty
            a[NoSuchPropertyException] shouldBe thrownBy {
              emptyConfig.generateTokenParameters
            }

            // Incomplete config: only 1 parameter is set. No object should be returned
            val incompleteConfig = AuthConfig(
              createSingletonCIMap(AuthConfig.ROOT_URL, url)
            )

            incompleteConfig.safeGenerateTokenParameters shouldBe empty
            a[NoSuchPropertyException] shouldBe thrownBy {
              incompleteConfig.generateTokenParameters
            }
          }

          it("when all parameters are defined") {

            // All parameters are set, we expect the object to exist
            val config = AuthConfig(
              createCIMap(
                Map(
                  AuthConfig.ROOT_URL -> url,
                  AuthConfig.USERNAME -> username,
                  AuthConfig.PASSWORD -> password,
                  AuthConfig.REFERER -> referer
                )
              )
            )

            val safeParameters = config.safeGenerateTokenParameters
            safeParameters shouldBe defined
            val v1 = safeParameters.get
            v1.username shouldBe username
            v1.password shouldBe password
            v1.referer shouldBe referer
            v1.duration shouldBe Duration.ofMinutes(AuthConfig.DEFAULT_TOKEN_EXPIRATION_MINUTES)

            val v2 = config.generateTokenParameters
            v2.username shouldBe username
            v2.password shouldBe password
            v2.referer shouldBe referer
            v2.duration shouldBe Duration.ofMinutes(AuthConfig.DEFAULT_TOKEN_EXPIRATION_MINUTES)
          }
        }
      }
    }
  }
}
