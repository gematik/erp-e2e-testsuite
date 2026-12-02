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

package de.gematik.test.erezept.integration.pki;

import static de.gematik.test.core.expectations.verifier.rawhttpverifier.RawHttpResponseVerifier.*;

import de.gematik.test.core.annotations.Actor;
import de.gematik.test.core.annotations.TestcaseId;
import de.gematik.test.core.expectations.requirements.ErpAfos;
import de.gematik.test.core.expectations.requirements.PrescriptionServiceVersion;
import de.gematik.test.erezept.ErpTest;
import de.gematik.test.erezept.actions.ResponseOfGetCapabilityStatement;
import de.gematik.test.erezept.actions.rawhttpactions.GetCertListResponse;
import de.gematik.test.erezept.actions.rawhttpactions.GetOcspListResponse;
import de.gematik.test.erezept.actions.rawhttpactions.VerifyRawHttp;
import de.gematik.test.erezept.actors.PatientActor;
import de.gematik.test.erezept.fhir.r4.erp.ErxCapabilityStatement;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@Slf4j
@ExtendWith(SerenityJUnit5Extension.class)
@DisplayName("Der OCSP_Response muss einen Sunset Header enthalten")
@Tag("PKI")
class OCSPListAndCertListHeaderIT extends ErpTest {

  @Actor(name = "Sina Hüllmann")
  private PatientActor patientActor;

  @SneakyThrows
  @TestcaseId("ERP_OCSPList_CerList_HEADER_VALIDATION_01")
  @Test
  @DisplayName(
      "Es muss sichergestellt werden, dass beim Aufruf des Endpunktes OCSPList ein Sunset Header "
          + "zurückgegeben wird.")
  void verifyOcspResponse() {

    this.config.equipWithRawHttp(patientActor);

    val interaction = patientActor.asksFor(new ResponseOfGetCapabilityStatement());
    ErxCapabilityStatement cs = interaction.getResponse().getExpectedResource();

    PrescriptionServiceVersion currentVersion =
        PrescriptionServiceVersion.from(cs.getSoftwareVersion());

    val r = patientActor.asksFor(GetOcspListResponse.fromBackend());

    if (currentVersion.isBetween(
        PrescriptionServiceVersion.V_1_19_0, PrescriptionServiceVersion.V_1_20_0)) {

      patientActor.attemptsTo(
          VerifyRawHttp.that(r, String.class)
              .andHttp(
                  containsHeaderWith("Sunset", "Wed, 31 Dec 2025 22:59:59 UTC", ErpAfos.A_25057))
              .isCorrect());

    } else {

      patientActor.attemptsTo(
          VerifyRawHttp.that(r, String.class)
              .andHttp(returnCode(200))
              .andHttp(containsHeaderWith("Content-Length", "0", ErpAfos.A_25057))
              .and(bodyIsEmpty(ErpAfos.A_25057))
              .isCorrect());
    }
  }

  @SneakyThrows
  @TestcaseId("ERP_OCSPList_CerList_HEADER_VALIDATION_02")
  @Test
  @DisplayName(
      "Es muss sichergestellt werden, dass beim Aufruf des Endpunktes CertList ein Sunset Header "
          + "zurückgegeben wird.")
  void verifyCertListResponse() {

    this.config.equipWithRawHttp(patientActor);

    val interaction = patientActor.asksFor(new ResponseOfGetCapabilityStatement());
    ErxCapabilityStatement cs = interaction.getResponse().getExpectedResource();

    PrescriptionServiceVersion currentVersion =
        PrescriptionServiceVersion.from(cs.getSoftwareVersion());

    val r = patientActor.asksFor(GetCertListResponse.fromBackend());

    if (currentVersion.isBetween(
        PrescriptionServiceVersion.V_1_19_0, PrescriptionServiceVersion.V_1_20_0)) {

      patientActor.attemptsTo(
          VerifyRawHttp.that(r, String.class)
              .andHttp(
                  containsHeaderWith("Sunset", "Wed, 31 Dec 2025 22:59:59 UTC", ErpAfos.A_25057))
              .isCorrect());

    } else {

      patientActor.attemptsTo(
          VerifyRawHttp.that(r, String.class)
              .andHttp(returnCode(200))
              .andHttp(containsHeaderWith("Content-Length", "0", ErpAfos.A_25057))
              .and(bodyIsEmpty(ErpAfos.A_25057))
              .isCorrect());
    }
  }

  @SneakyThrows
  @TestcaseId("ERP_OCSPList_CerList_HEADER_VALIDATION_03")
  @Test
  @DisplayName(
      "Es muss sichergestellt werden, dass beim Aufruf des Endpunktes OCSPList kein Deprecation "
          + "Header zurückgegeben wird.")
  void verifyOcspResponseHasNoDeprecationHeader() {

    this.config.equipWithRawHttp(patientActor);

    val r = patientActor.asksFor(GetOcspListResponse.fromBackend());

    patientActor.attemptsTo(
        VerifyRawHttp.that(r, String.class)
            .andHttp(hasNoHeaderWith("Deprecation", ErpAfos.A_25057))
            .andHttp(hasNoHeaderWith("Deprication", ErpAfos.A_25057))
            .isCorrect());
  }

  @SneakyThrows
  @TestcaseId("ERP_OCSPList_CerList_HEADER_VALIDATION_04")
  @Test
  @DisplayName(
      "Es muss sichergestellt werden, dass beim Aufruf des Endpunktes CertList kein Deprecation "
          + "Header zurückgegeben wird.")
  void verifyCertListResponseHasNoDeprecationHeader() {

    this.config.equipWithRawHttp(patientActor);

    val r = patientActor.asksFor(GetCertListResponse.fromBackend());

    patientActor.attemptsTo(
        VerifyRawHttp.that(r, String.class)
            .andHttp(hasNoHeaderWith("Deprecation", ErpAfos.A_25057))
            .andHttp(hasNoHeaderWith("Deprication", ErpAfos.A_25057))
            .isCorrect());
  }
}
