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

package de.gematik.test.core.expectations.verifier.pki;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import com.github.tomakehurst.wiremock.junit5.WireMockExtension;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import de.gematik.bbriccs.crypto.CryptoSystem;
import de.gematik.bbriccs.konnektor.SoftKonSigner;
import de.gematik.bbriccs.konnektor.utils.OcspTokenGenerator;
import de.gematik.bbriccs.smartcards.Hba;
import de.gematik.bbriccs.smartcards.SmartcardArchive;
import de.gematik.test.core.expectations.requirements.CoverageReporter;
import de.gematik.test.erezept.fhir.r4.erp.ErxAcceptBundle;
import eu.europa.esig.dss.spi.x509.revocation.ocsp.OCSPToken;
import java.time.ZonedDateTime;
import java.util.Base64;
import java.util.List;
import lombok.SneakyThrows;
import lombok.val;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

@WireMockTest
class QesVerifierTest {

  private static Hba hba;
  private static OCSPToken selfSignedOcspToken1;
  private static OCSPToken selfSignedOcspToken2;
  private static OCSPToken offlineOcspToken;

  @RegisterExtension
  static WireMockExtension wiremock =
      WireMockExtension.newInstance()
          .options(WireMockConfiguration.wireMockConfig().dynamicPort())
          .build();

  @SneakyThrows
  @BeforeAll
  static void setup() {
    hba = SmartcardArchive.fromResources().getHbaByICCSN("80276883110000095767");
    byte[] cachedOcsp;
    try (val stream =
        QesVerifierTest.class.getResourceAsStream(
            "/ocsp/ocspResponse_80276883110000095767.base64")) {
      cachedOcsp = Base64.getMimeDecoder().decode(stream.readAllBytes());
    }
    wiremock.stubFor(
        post(urlEqualTo("/status/ecc-qocsp"))
            .willReturn(
                aResponse()
                    .withHeader("Content-Type", "application/ocsp-response")
                    .withBody(cachedOcsp)
                    .withStatus(200)));

    offlineOcspToken =
        OcspTokenGenerator.with(
                hba.getQesCertificate(CryptoSystem.DEFAULT_CRYPTO_SYSTEM).getX509Certificate())
            .asOnlineToken(wiremock.baseUrl() + "/status/ecc-qocsp");

    val producedAt = ZonedDateTime.now();
    selfSignedOcspToken1 =
        OcspTokenGenerator.with(
                hba.getQesCertificate(CryptoSystem.DEFAULT_CRYPTO_SYSTEM).getX509Certificate())
            .asSelfSignedToken(producedAt, producedAt.minusDays(5));
    selfSignedOcspToken2 =
        OcspTokenGenerator.with(
                hba.getQesCertificate(CryptoSystem.DEFAULT_CRYPTO_SYSTEM).getX509Certificate())
            .asSelfSignedToken(producedAt, producedAt.minusDays(1));
  }

  @Test
  void shouldVerifyValidQes() {
    CoverageReporter.getInstance().startTestcase("don't care");

    val validSignedQes =
        SoftKonSigner.signQES(hba, CryptoSystem.DEFAULT_CRYPTO_SYSTEM)
            .signDocument(List.of(offlineOcspToken), new byte[] {1, 2, 3});
    val acceptBundle = mock(ErxAcceptBundle.class);
    when(acceptBundle.getSignedKbvBundle()).thenReturn(validSignedQes);

    val verifierQes = OCSPRespVerifier.isQesValid();
    verifierQes.apply(acceptBundle);

    val verifierContainsOnlineOcsp = OCSPRespVerifier.containsOcspResp(offlineOcspToken);
    verifierContainsOnlineOcsp.apply(acceptBundle);
  }

  @Test
  void shouldReplaceOcspResp() {
    CoverageReporter.getInstance().startTestcase("don't care");
    val validSignedQes =
        SoftKonSigner.signQES(hba, CryptoSystem.DEFAULT_CRYPTO_SYSTEM)
            .signDocument(List.of(selfSignedOcspToken1), new byte[] {1, 2, 3});
    val acceptBundle = mock(ErxAcceptBundle.class);
    when(acceptBundle.getSignedKbvBundle()).thenReturn(validSignedQes);

    val verifier = OCSPRespVerifier.replacedOcspResp(selfSignedOcspToken2);
    verifier.apply(acceptBundle);
  }
}
