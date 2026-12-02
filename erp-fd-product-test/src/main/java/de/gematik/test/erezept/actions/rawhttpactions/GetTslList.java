/*
 * Copyright (Change Date see Readme), gematik GmbH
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
 *
 * *******
 *
 * For additional notes and disclaimer from gematik and in case of changes by gematik find details in the "Readme" file.
 */

package de.gematik.test.erezept.actions.rawhttpactions;

import static de.gematik.test.erezept.actions.rawhttpactions.UnirestUtil.serializeResponse;

import de.gematik.bbriccs.pki.TslListWrapper;
import de.gematik.test.erezept.abilities.TslAbility;
import de.gematik.test.erezept.common.screenplay.util.SafeAbility;
import kong.unirest.core.HttpResponse;
import lombok.AllArgsConstructor;
import lombok.val;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.core.Serenity;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Question;

@AllArgsConstructor
public class GetTslList implements Question<HttpResponse<TslListWrapper>> {

  public static GetTslList direct() {
    return new GetTslList();
  }

  @Override
  @Step("{0} ruft vom Backend die TSL Zertifikate ab")
  public HttpResponse<TslListWrapper> answeredBy(Actor actor) {
    val ability = SafeAbility.getAbility(actor, TslAbility.class);
    val response = ability.getTSLCertificate();

    val responseString = serializeResponse(response);
    Serenity.recordReportData().withTitle("Response").andContents(responseString);

    return response;
  }
}
