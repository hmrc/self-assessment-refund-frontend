/*
 * Copyright 2023 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.selfassessmentrefundfrontend.controllers.refundRequestJourney

import com.github.tomakehurst.wiremock.stubbing.StubMapping
import play.api.http.Status
import play.api.mvc.Result
import play.api.test.FakeRequest
import play.api.test.Helpers._
import support.ItSpec
import uk.gov.hmrc.selfassessmentrefundfrontend.model.PaymentMethod.{BACS, Card}
import uk.gov.hmrc.selfassessmentrefundfrontend.pages.{HowYouWillGetYourRefundAISPageTesting, HowYouWillGetYourRefundPageTesting}
import uk.gov.hmrc.selfassessmentrefundfrontend.testdata.TdAll
import uk.gov.hmrc.selfassessmentrefundfrontend.testdata.TdSupport.FakeRequestOps

import scala.concurrent.Future

class HowYouWillGetYourRefundControllerSpec extends ItSpec with HowYouWillGetYourRefundPageTesting {

  val controller: HowYouWillGetYourRefundController =
    fakeApplication().injector.instanceOf[HowYouWillGetYourRefundController]

  "the How You Will Get Your Refund Controller" when {
    "called on 'onPageLoad" should {
      "show 'How You Will Get Your Refund' page" in {
        setupStubsForShowRepayment(lastPaymentByCard = true)
        val response = controller.onPageLoad(TdAll.request)
        response.checkPageIsDisplayed(
          expectedHeading = "How you will get the refund",
          expectedServiceLink = "http://localhost:9092/manage-self-assessment/financials/money-in-your-account",
          contentChecks = checkPageContent(isAgent = false),
          expectedStatus = Status.OK,
          journey = "request"
        )
      }
      "show welsh 'How You Will Get Your Refund' page" in {
        setupStubsForShowRepayment(lastPaymentByCard = true)
        val response = controller.onPageLoad(TdAll.welshRequest)
        response.checkPageIsDisplayed(
          expectedHeading = "Sut y byddwch yn cael yr ad-daliad",
          expectedServiceLink = "http://localhost:9092/manage-self-assessment/financials/money-in-your-account",
          contentChecks = checkPageContentWelsh(isAgent = false),
          expectedStatus = Status.OK,
          journey = "request",
          welsh = true
        )
      }
    }

    "called on 'onPageLoadAgent" should {
      "show 'How Your Client Will Get The Refund' page" in {
        setupStubsForShowRepayment(lastPaymentByCard = true)
        val response = controller.onPageLoadAgent(TdAll.request)
        response.checkPageIsDisplayed(
          expectedHeading = "How your client will get the refund",
          expectedServiceLink = "http://localhost:9092/manage-self-assessment/financials/agents/money-in-your-account",
          contentChecks = checkPageContent(isAgent = true),
          expectedStatus = Status.OK,
          journey = "request"
        )
      }
      "show welsh 'How Your Client Will Get The Refund' page" in {
        setupStubsForShowRepayment(lastPaymentByCard = true)
        val response = controller.onPageLoadAgent(TdAll.welshRequest)
        response.checkPageIsDisplayed(
          expectedHeading = "Sut y bydd eich cleient yn cael yr ad-daliad",
          expectedServiceLink = "http://localhost:9092/manage-self-assessment/financials/agents/money-in-your-account",
          contentChecks = checkPageContentWelsh(isAgent = true),
          expectedStatus = Status.OK,
          journey = "request",
          welsh = true
        )
      }
    }

    "called on 'onSubmit'" should {
      "redirect to /account-type" in {
        setupStubsForShowRepayment(lastPaymentByCard = true)
        val response = controller.onSubmit(TdAll.request)
        status(response) shouldBe Status.SEE_OTHER
        redirectLocation(response) shouldBe Some("/request-a-self-assessment-refund/account-type")
      }
    }

    def setupStubsForShowRepayment(lastPaymentByCard: Boolean): StubMapping =
      if (lastPaymentByCard) {
        stubBackendLastPaymentMethod(Card)
        stubBackendBusinessJourney(method = Some(Card))
      } else {
        stubBackendLastPaymentMethod(BACS)
        stubBackendBusinessJourney()
      }
  }
}

class HowYouWillGetYourRefundControllerAISSpec extends ItSpec with HowYouWillGetYourRefundAISPageTesting {

  val controller: HowYouWillGetYourRefundController =
    fakeApplication().injector.instanceOf[HowYouWillGetYourRefundController]

  "the How You Will Get Your Refund Controller" when {
    "called on 'onPageLoadAis'" should {

      "show 'How You Will Get Your Refund' page" in {
        setupStubsForShowRepayment(lastPaymentByCard = true)
        val response = controller.onPageLoadAis(TdAll.request)
        response.checkPageIsDisplayed(
          expectedHeading = "How you will get the refund",
          expectedServiceLink = "http://localhost:9092/manage-self-assessment/financials/money-in-your-account",
          contentChecks = checkPageContent,
          expectedStatus = Status.OK,
          journey = "request"
        )
      }
    }

    "call on 'onSubmitAis'" should {
      "redirect to /open-banking-ais/go" in {
        setupStubsForShowRepayment(lastPaymentByCard = true)
        val response = controller.onSubmitAis(TdAll.request)
        status(response) shouldBe Status.SEE_OTHER
        redirectLocation(response) shouldBe Some("/request-a-self-assessment-refund/open-banking-ais/go")
      }
    }
  }

  def setupStubsForShowRepayment(lastPaymentByCard: Boolean): StubMapping =
    if (lastPaymentByCard) {
      stubBackendLastPaymentMethod(Card)
      stubBackendBusinessJourney(method = Some(Card))
    } else {
      stubBackendLastPaymentMethod(BACS)
      stubBackendBusinessJourney()
    }
}

class HowYouWillGetYourRefundControllerAISDisabledSpec extends ItSpec {

  override lazy val configOverrides: Map[String, Any] = Map(
    "features.ais" -> false
  )

  val controller = app.injector.instanceOf[HowYouWillGetYourRefundController]

  "GET /how-you-will-get-the-refund-sign-into-your-bank" when {

    val fakeRequest = FakeRequest().withSessionId().withAuthToken()

    "called" should {

      "return NotImplemented" in {
        stubBackendJourneyId()

        val result: Future[Result] = controller.onPageLoadAis(fakeRequest)

        status(result) shouldBe Status.NOT_IMPLEMENTED
      }
    }
  }
}
