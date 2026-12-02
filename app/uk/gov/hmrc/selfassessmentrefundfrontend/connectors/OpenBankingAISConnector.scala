/*
 * Copyright 2026 HM Revenue & Customs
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

package uk.gov.hmrc.selfassessmentrefundfrontend.connectors

import play.api.libs.json.Json
import play.api.libs.ws.writeableOf_JsValue
import uk.gov.hmrc.http.HttpReads.Implicits.*
import uk.gov.hmrc.http.client.HttpClientV2
import uk.gov.hmrc.http.{HeaderCarrier, StringContextOps}
import uk.gov.hmrc.selfassessmentrefundfrontend.config.AppConfig
import uk.gov.hmrc.selfassessmentrefundfrontend.model.ais.{CreateJourneyRequest, CreateJourneyResponse}

import java.net.URL
import javax.inject.{Inject, Singleton}
import scala.concurrent.{ExecutionContext, Future}

@Singleton
class OpenBankingAISConnector @Inject() (
  appConfig: AppConfig,
  http:      HttpClientV2
):

  private val createJourneyUrl: URL = url"${appConfig.openBankingAisCreateJourneyUrl}"

  def createJourney(
    createJourneyRequest: CreateJourneyRequest
  )(using HeaderCarrier, ExecutionContext): Future[CreateJourneyResponse] =
    http
      .post(createJourneyUrl)
      .withBody(Json.toJson(createJourneyRequest))
      .execute[CreateJourneyResponse]
