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

package de.gematik.test.erezept.actions.rawhttp;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import de.gematik.test.erezept.abilities.RawHttpAbility;
import de.gematik.test.erezept.actions.rawhttpactions.GetCertListResponse;
import kong.unirest.core.Unirest;
import lombok.val;
import net.serenitybdd.screenplay.actors.Cast;
import net.serenitybdd.screenplay.actors.OnStage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@WireMockTest()
class GetCertListResponseTest {
  @RegisterExtension
  static WireMockExtension wiremockExtension =
      WireMockExtension.newInstance().options(WireMockConfiguration.wireMockConfig()).build();

  @BeforeEach
  void setup() {
    OnStage.setTheStage(Cast.ofStandardActors());
  }

  @AfterEach
  void clearUp() {
    OnStage.drawTheCurtain();
  }

  @Test
  void shouldGetResponse() {
    val actor = OnStage.theActor("Leonie");
    val client = Unirest.spawnInstance();
    client
        .config()
        .defaultBaseUrl(wiremockExtension.baseUrl())
        .addDefaultHeader("X-api-key", "123456789abc");
    val rawHttpAbility = new RawHttpAbility(client);
    actor.can(rawHttpAbility);
    String body = null;
    wiremockExtension.stubFor(
        get(urlEqualTo("/CertList")).willReturn(aResponse().withStatus(200).withBody(body)));
    val response = assertDoesNotThrow(() -> actor.asksFor(GetCertListResponse.fromBackend()));
    assertEquals(200, response.getStatus());
  }
}
