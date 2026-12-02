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

package de.gematik.test.core.expectations.tprescriptionverifier;

import static de.gematik.test.core.expectations.verifier.tprescriptionverifier.CarbonCopyVerifier.*;
import static de.gematik.test.erezept.fhir.valuesets.eu.EuPartNaming.*;
import static org.junit.jupiter.api.Assertions.*;

import de.gematik.bbriccs.fhir.de.value.KVNR;
import de.gematik.bbriccs.fhir.de.value.PZN;
import de.gematik.bbriccs.fhir.de.value.TelematikID;
import de.gematik.bbriccs.rest.headers.HttpHeader;
import de.gematik.bbriccs.utils.ResourceLoader;
import de.gematik.test.core.expectations.requirements.CoverageReporter;
import de.gematik.test.core.expectations.requirements.ErpAfos;
import de.gematik.test.core.expectations.verifier.tprescriptionverifier.CarbonCopyVerifier;
import de.gematik.test.erezept.actions.trezept.VerifyTRegisterCarbonCopy;
import de.gematik.test.erezept.eml.fhir.builder.componentbuilder.dgmp.DosageDgMPBuilder;
import de.gematik.test.erezept.eml.fhir.builder.componentbuilder.dgmp.TimingBuilder;
import de.gematik.test.erezept.eml.fhir.r4.dgmp.DosageDgMP;
import de.gematik.test.erezept.eml.fhir.valuesets.BmpDosiereinheit;
import de.gematik.test.erezept.fhir.builder.erp.ErxMedicationDispenseBuilder;
import de.gematik.test.erezept.fhir.builder.erp.GemErpMedicationFaker;
import de.gematik.test.erezept.fhir.profiles.version.ErpWorkflowVersion;
import de.gematik.test.erezept.fhir.r4.erp.ErxMedicationDispense;
import de.gematik.test.erezept.fhir.r4.erp.ErxMedicationDispenseBundle;
import de.gematik.test.erezept.fhir.r4.erp.GemErpMedication;
import de.gematik.test.erezept.fhir.r4.erp.tprescription.ErpTPrescriptionCarbonCopy;
import de.gematik.test.erezept.fhir.testutil.ErpFhirParsingTest;
import de.gematik.test.erezept.fhir.values.PrescriptionId;
import de.gematik.test.erezept.fhir.valuesets.Darreichungsform;
import de.gematik.test.erezept.trezept.TRegisterLog;
import de.gematik.test.erezept.trezept.TRegisterMockDownloadRequest;
import java.util.Date;
import java.util.List;
import lombok.val;
import org.apache.commons.lang3.tuple.Pair;
import org.hl7.fhir.r4.model.MedicationDispense;
import org.hl7.fhir.r4.model.Timing;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CarbonCopyVerifierTest extends ErpFhirParsingTest {

  private static final ErpTPrescriptionCarbonCopy ERP_T_PRESCRIPTION_CARBON_COPY =
      parser.decode(
          ErpTPrescriptionCarbonCopy.class,
          ResourceLoader.readFileFromResource("TPrescription/Parameters-TRP-Carbon-Copy.json"));
  private List<Pair<ErxMedicationDispense, GemErpMedication>> correctMedicationDispenseBundle;
  private List<Pair<ErxMedicationDispense, GemErpMedication>> incorrectMedicationDispenseBundle;

  @BeforeEach
  void setupTestData() {
    CoverageReporter.getInstance().startTestcase("not needed");

    val correctMedication =
        GemErpMedicationFaker.forPznMedication()
            .withPzn(PZN.from("19201712"), "Pomalidomid Accord 1 mg 21 x 1 Hartkapseln")
            .withDarreichungsform(Darreichungsform.HKP)
            .fake();
    val correctMedicationDispense =
        ErxMedicationDispenseBuilder.forKvnr(KVNR.from(""))
            .version(ErpWorkflowVersion.V1_6)
            .performerId(TelematikID.random())
            .prescriptionId(PrescriptionId.from("166.100.000.000.001.39"))
            .status("completed") // default COMPLETED
            .whenPrepared(new Date())
            .whenHandedOver(new Date())
            .batch("123456", new Date())
            .wasSubstituted(true)
            .medication(correctMedication)
            .build();

    correctMedicationDispenseBundle =
        List.of(Pair.of(correctMedicationDispense, correctMedication));

    val incorrectMedication =
        GemErpMedicationFaker.forPznMedication()
            .withPzn(PZN.from("11111111"), "Fruchtgummies die extra weichen")
            .withDarreichungsform(Darreichungsform.KDA)
            .fake();
    val incorrectMedicationDispense =
        ErxMedicationDispenseBuilder.forKvnr(KVNR.from(""))
            .version(ErpWorkflowVersion.V1_6)
            .performerId(TelematikID.random())
            .prescriptionId(PrescriptionId.from("166.100.111.000.111.11"))
            .status("completed") // default COMPLETED
            .whenPrepared(new Date())
            .whenHandedOver(new Date())
            .batch("123456", new Date())
            .wasSubstituted(true)
            .medication(incorrectMedication)
            .build();
    incorrectMedicationDispenseBundle =
        List.of(Pair.of(incorrectMedicationDispense, incorrectMedication));
  }

  @Test
  void shouldVerifyPznCorrect() {
    val step = checkPznFromGemMedication(correctMedicationDispenseBundle);
    assertDoesNotThrow(() -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldThrowWhileVerifiingPzn() {
    val step = checkPznFromGemMedication(incorrectMedicationDispenseBundle);
    assertThrows(AssertionError.class, () -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldVerifyMedicationNameCorrect() {
    val step = checkMedicationName(correctMedicationDispenseBundle);
    assertDoesNotThrow(() -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldThrowWhileVerifyMedicationName() {
    val step = checkMedicationName(incorrectMedicationDispenseBundle);
    assertThrows(AssertionError.class, () -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldVerifyPrescriptionIdCorrect() {
    val step = checkPrescriptionId(correctMedicationDispenseBundle);
    assertDoesNotThrow(() -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldThrowWhileVerifyPrescriptionId() {
    val step = checkPrescriptionId(incorrectMedicationDispenseBundle);
    assertThrows(AssertionError.class, () -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldVerifyDarreichungsformInPrescriptionCorrect() {
    val step = checkDarreichungsformInPrescription(correctMedicationDispenseBundle);
    assertDoesNotThrow(() -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldThrowWhileVerifyDarreichungsformInPrescription() {
    val step = checkDarreichungsformInPrescription(incorrectMedicationDispenseBundle);
    assertThrows(AssertionError.class, () -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldVerifyDarreichungsformInDispensationCorrect() {
    val step = checkDarreichungsformInDispensation(correctMedicationDispenseBundle);
    assertDoesNotThrow(() -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldThrowWhileVerifyDarreichungsformInDispensation() {
    val step = checkDarreichungsformInDispensation(incorrectMedicationDispenseBundle);
    assertThrows(AssertionError.class, () -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldCompareDosageDgMPsWhenBothHaveNoDosages() {
    val bundle = toBundle(correctMedicationDispenseBundle.get(0).getLeft());
    val step = compareDosageDgMPsInDispAndCarbCopy(ErpAfos.A_27827, bundle);
    assertDoesNotThrow(() -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldCompareDosageDgMPsWhenBothHaveSameDosage() {
    val dosage = buildDosage(2, 1);
    val dispense = buildDispenseWithDosage(dosage);
    val carbonCopy = carbonCopyWithDosage(buildDosage(2, 1));

    val step = compareDosageDgMPsInDispAndCarbCopy(ErpAfos.A_27827, toBundle(dispense));
    assertDoesNotThrow(() -> step.apply(carbonCopy));
  }

  @Test
  void shouldThrowWhileCompareDosageDgMPsWhenCarbonCopyHasNoDosage() {
    val dispense = buildDispenseWithDosage(buildDosage(2, 1));

    val step = compareDosageDgMPsInDispAndCarbCopy(ErpAfos.A_27827, toBundle(dispense));
    assertThrows(AssertionError.class, () -> step.apply(ERP_T_PRESCRIPTION_CARBON_COPY));
  }

  @Test
  void shouldThrowWhileCompareDosageDgMPsWhenDosagesDiffer() {
    val dispense = buildDispenseWithDosage(buildDosage(2, 1));
    val carbonCopy = carbonCopyWithDosage(buildDosage(5, 3));

    val step = compareDosageDgMPsInDispAndCarbCopy(ErpAfos.A_27827, toBundle(dispense));
    assertThrows(AssertionError.class, () -> step.apply(carbonCopy));
  }

  @Test
  void shouldThrowWhileCompareDosageDgMPsWithEmptyBundle() {
    val emptyBundle = new ErxMedicationDispenseBundle();
    assertThrows(
        AssertionError.class,
        () -> compareDosageDgMPsInDispAndCarbCopy(ErpAfos.A_27827, emptyBundle));
  }

  private static ErxMedicationDispenseBundle toBundle(ErxMedicationDispense dispense) {
    val bundle = new ErxMedicationDispenseBundle();
    bundle.addEntry().setResource(dispense);
    return bundle;
  }

  private static DosageDgMP buildDosage(int dose, int frequency) {
    return DosageDgMPBuilder.dosageBuilder(dose, BmpDosiereinheit.MG)
        .timing(
            TimingBuilder.forRepeatComp()
                .frequency(frequency)
                .period(1, Timing.UnitsOfTime.D)
                .build())
        .build();
  }

  private ErxMedicationDispense buildDispenseWithDosage(DosageDgMP dosage) {
    val medication = correctMedicationDispenseBundle.get(0).getRight();
    return ErxMedicationDispenseBuilder.forKvnr(KVNR.from(""))
        .version(ErpWorkflowVersion.V1_6)
        .performerId(TelematikID.random())
        .prescriptionId(PrescriptionId.from("166.100.000.000.001.39"))
        .status("completed")
        .whenPrepared(new Date())
        .whenHandedOver(new Date())
        .batch("123456", new Date())
        .wasSubstituted(true)
        .medication(medication)
        .dgmp(dosage)
        .build();
  }

  private static ErpTPrescriptionCarbonCopy carbonCopyWithDosage(DosageDgMP dosage) {
    val carbonCopy =
        parser.decode(
            ErpTPrescriptionCarbonCopy.class,
            ResourceLoader.readFileFromResource("TPrescription/Parameters-TRP-Carbon-Copy.json"));
    val medicationDispense =
        carbonCopy.getParameter().stream()
            .filter(p -> p.getName().equals(RX_DISPENSATION.getCode()))
            .flatMap(p -> p.getPart().stream())
            .filter(p -> p.getName().equals(DISPENSEINFORMATION.getCode()))
            .flatMap(p -> p.getPart().stream())
            .filter(p -> p.getName().equals(MED_DISPENSE.getCode()))
            .map(p -> (MedicationDispense) p.getResource())
            .findFirst()
            .orElseThrow();
    // getMedicationDispense() liefert eine Kopie, daher wird die Ressource im Part direkt
    // verändert
    medicationDispense.addDosageInstruction(dosage);
    return carbonCopy;
  }

  @Test
  void shouldFailWhenAccessTokenIsMissing() {
    val request = new TRegisterMockDownloadRequest("166.000.000.000.973.21");

    val log = new TRegisterLog(System.currentTimeMillis(), "id", "166.000.000.000.973.21", request);

    val logs = List.of(log);

    val result = CarbonCopyVerifier.checkPresenceAccessToken().getPredicate().test(logs);

    assertFalse(result);
  }

  @Test
  void shouldCheckAccessToken() {
    var request = new TRegisterMockDownloadRequest("166.000.000.000.973.21");
    request.headers().add(new HttpHeader("Authorization", "Bearer AccessToken"));

    var log = new TRegisterLog(System.currentTimeMillis(), "id", "166.000.000.000.973.21", request);

    var logs = List.of(log);

    var verifier =
        VerifyTRegisterCarbonCopy.from(
            logs, PrescriptionId.from("166.000.000.000.973.21"), null, false);

    assertDoesNotThrow(verifier::checkAccessToken);
  }

  @Test
  void shouldFailWhenAccessTokenIsInvalid() {
    var request = new TRegisterMockDownloadRequest("166.000.000.000.973.21");
    request.headers().add(new HttpHeader("Authorization", "AccessToken"));

    var log = new TRegisterLog(System.currentTimeMillis(), "id", "166.000.000.000.973.21", request);

    var logs = List.of(log);

    var result = CarbonCopyVerifier.checkPresenceAccessToken().getPredicate().test(logs);

    assertFalse(result);
  }
}
