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

package de.gematik.test.core.expectations.emlverifier;

import static de.gematik.test.core.expectations.verifier.emlverifier.EpaOpProvideDispensationVerifier.*;
import static org.junit.jupiter.api.Assertions.*;

import de.gematik.bbriccs.fhir.codec.FhirCodec;
import de.gematik.bbriccs.fhir.de.DeBasisProfilCodeSystem;
import de.gematik.bbriccs.fhir.de.value.ATC;
import de.gematik.bbriccs.fhir.de.value.KVNR;
import de.gematik.bbriccs.fhir.de.value.TelematikID;
import de.gematik.bbriccs.utils.ResourceLoader;
import de.gematik.test.core.expectations.requirements.CoverageReporter;
import de.gematik.test.core.expectations.requirements.ErpBfd;
import de.gematik.test.core.expectations.verifier.VerificationStep;
import de.gematik.test.core.expectations.verifier.emlverifier.EpaOpProvideDispensationVerifier;
import de.gematik.test.erezept.eml.fhir.EpaFhirFactory;
import de.gematik.test.erezept.eml.fhir.builder.componentbuilder.dgmp.DosageDgMPBuilder;
import de.gematik.test.erezept.eml.fhir.builder.componentbuilder.dgmp.TimingBuilder;
import de.gematik.test.erezept.eml.fhir.profile.EpaMedicationStructDef;
import de.gematik.test.erezept.eml.fhir.r4.EpaMedication;
import de.gematik.test.erezept.eml.fhir.r4.EpaOpProvideDispensation;
import de.gematik.test.erezept.eml.fhir.valuesets.BmpDosiereinheit;
import de.gematik.test.erezept.fhir.builder.erp.ErxMedicationDispenseBuilder;
import de.gematik.test.erezept.fhir.builder.erp.ErxMedicationDispenseFaker;
import de.gematik.test.erezept.fhir.date.DateConverter;
import de.gematik.test.erezept.fhir.profiles.version.ErpWorkflowVersion;
import de.gematik.test.erezept.fhir.r4.erp.GemErpMedication;
import de.gematik.test.erezept.fhir.r4.kbv.KbvErpMedication;
import de.gematik.test.erezept.fhir.testutil.ErpFhirBuildingTest;
import de.gematik.test.erezept.fhir.values.PrescriptionId;
import de.gematik.test.erezept.fhir.valuesets.MedicationCategory;
import java.time.LocalDate;
import java.time.Month;
import java.util.Date;
import java.util.List;
import java.util.function.Predicate;
import lombok.val;
import org.hl7.fhir.r4.model.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class EpaOpProvideDispensationVerifierTest extends ErpFhirBuildingTest {
  private static final Date testDate_22_01_2025 =
      DateConverter.getInstance().localDateToDate(LocalDate.of(2025, Month.JANUARY, 22));
  private static EpaOpProvideDispensation validEpaOpProvideDispensation;
  private static EpaOpProvideDispensation epaOpProvideDispensationFromMock;

  private static FhirCodec fhir;

  @BeforeAll
  static void setup() {
    CoverageReporter.getInstance().startTestcase("not needed");
    fhir = EpaFhirFactory.create();
    validEpaOpProvideDispensation =
        fhir.decode(
            EpaOpProvideDispensation.class,
            ResourceLoader.readFileFromResource(
                "fhir/valid/parameters/Parameters-example-epa-op-provide-dispensation-erp-input-parameters-1.json"));
    epaOpProvideDispensationFromMock =
        fhir.decode(
            EpaOpProvideDispensation.class,
            ResourceLoader.readFileFromResource(
                "fhir/valid/parameters/1.3.0/epaOpProvDispenseInputFromEpaMock.json"));
  }

  private static GemErpMedication getMedication() {
    val medication = new GemErpMedication();
    medication
        .getCode()
        .getCoding()
        .add(
            DeBasisProfilCodeSystem.PZN
                .asCoding("10019621")
                .setDisplay("IBU-ratiopharm 400mg akut Schmerztabletten"));
    medication
        .getCode()
        .getCoding()
        .add(new Coding(DeBasisProfilCodeSystem.ATC.getCanonicalUrl(), "M01AE01", "Ibuprofen"));
    return medication;
  }

  @Test
  void shouldVerifyPrescriptionIdInEmlDispensationCorrect() {
    val step = emlDispensationIdIsEqualTo(PrescriptionId.from("160.153.303.257.459"));
    assertDoesNotThrow(() -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyPrescriptionIdInEmlDispensation() {
    val step = emlDispensationIdIsEqualTo(PrescriptionId.from("123-FailID"));
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldVerifyWhenHandedOverInEmlDispensationCorrect() {
    val step = emlHandedOverIsEqualTo(testDate_22_01_2025);
    assertDoesNotThrow(() -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyWhenHandedOverInEmlDispensation() {
    val testDate = DateConverter.getInstance().localDateToDate(LocalDate.of(2020, Month.JULY, 31));
    val step = emlHandedOverIsEqualTo(testDate);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldVerifyMedicationInEmlDispensationCorrect() {
    val medication = new KbvErpMedication();
    medication
        .getCode()
        .getCoding()
        .add(
            DeBasisProfilCodeSystem.PZN
                .asCoding("10019621")
                .setDisplay("IBU-ratiopharm 400mg akut Schmerztabletten"));
    medication
        .getCode()
        .getCoding()
        .add(new Coding(DeBasisProfilCodeSystem.ATC.getCanonicalUrl(), "M01AE01", "Ibuprofen"));
    val step = emlMedicationMapsTo(medication);
    assertDoesNotThrow(() -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationInEmlDispensationCausedByWrongPznValue() {
    val medication = new KbvErpMedication();
    medication.getCode().getCoding().add(DeBasisProfilCodeSystem.PZN.asCoding("1111111"));

    medication
        .getCode()
        .getCoding()
        .add(new Coding(DeBasisProfilCodeSystem.ATC.getCanonicalUrl(), "M01AE01", "Ibuprofen"));
    val step = emlMedicationMapsTo(medication);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationInEmlDispensationCausedByWrongAtcValue() {
    val medication = new KbvErpMedication();
    medication
        .getCode()
        .getCoding()
        .add(
            DeBasisProfilCodeSystem.PZN
                .asCoding("10019621")
                .setDisplay("IBU-ratiopharm 400mg akut Schmerztabletten"));
    medication
        .getCode()
        .getCoding()
        .add(new Coding(DeBasisProfilCodeSystem.ATC.getCanonicalUrl(), "M1234567", "Ibuprofen"));
    val step = emlMedicationMapsTo(medication);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationInEmlDispensationCausedByWrongAskValue() {
    val medication = new KbvErpMedication();
    medication
        .getCode()
        .getCoding()
        .add(
            DeBasisProfilCodeSystem.PZN
                .asCoding("10019621")
                .setDisplay("IBU-ratiopharm 400mg akut Schmerztabletten"));
    medication.getCode().getCoding().add(DeBasisProfilCodeSystem.ASK.asCoding("M1234567"));
    val step = emlMedicationMapsTo(medication);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationInEmlDispensationCausedByWrongPznSystem() {
    val medication = new KbvErpMedication();
    val system = DeBasisProfilCodeSystem.PZN.getCanonicalUrl().replaceFirst("fhir", "FooBar");
    medication.getCode().getCoding().add(new Coding(system, "123456789", "Ibuprofen"));
    val step = emlMedicationMapsTo(medication);

    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationInEmlDispensationCausedByWrongAtcSystem() {
    val medication = new KbvErpMedication();
    val system = DeBasisProfilCodeSystem.ATC.getCanonicalUrl().replaceFirst("fhir", "FooBar");
    medication
        .getCode()
        .getCoding()
        .add(
            DeBasisProfilCodeSystem.PZN
                .asCoding("10019621")
                .setDisplay("IBU-ratiopharm 400mg akut Schmerztabletten"));
    medication.getCode().getCoding().add(new Coding(system, "123456789", "Ibuprofen"));
    val step = emlMedicationMapsTo(medication);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationInEmlDispensationCausedByWrongAskSystem() {
    val medication = new KbvErpMedication();
    val system = DeBasisProfilCodeSystem.ASK.getCanonicalUrl().replaceFirst("fhir", "FooBar");
    medication
        .getCode()
        .getCoding()
        .add(
            DeBasisProfilCodeSystem.PZN
                .asCoding("10019621")
                .setDisplay("IBU-ratiopharm 400mg akut Schmerztabletten"));
    medication.getCode().getCoding().add(new Coding(system, "M01AE21", "Ibuprofen"));
    val step = emlMedicationMapsTo(medication);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationInEmlDispensationCausedByTooManyMedications() {
    val medication = new KbvErpMedication();
    medication
        .getCode()
        .getCoding()
        .add(
            DeBasisProfilCodeSystem.PZN
                .asCoding("10019621")
                .setDisplay("IBU-ratiopharm 400mg akut Schmerztabletten"));
    medication
        .getCode()
        .getCoding()
        .add(
            DeBasisProfilCodeSystem.ASK
                .asCoding("10019621")
                .setDisplay("IBU-ratiopharm 400mg akut Schmerztabletten"));
    medication
        .getCode()
        .getCoding()
        .add(new Coding(DeBasisProfilCodeSystem.ATC.getCanonicalUrl(), "M01AE01", "Ibuprofen"));
    val step = emlMedicationMapsTo(medication);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationInEmlDispensationCausedByNotEnoughMedications() {
    val medication = new KbvErpMedication();
    medication
        .getCode()
        .getCoding()
        .add(new Coding(DeBasisProfilCodeSystem.ATC.getCanonicalUrl(), "M01AE01", "Ibuprofen"));
    val step = emlMedicationMapsTo(medication);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldVerifyMedicationDispenseInEmlDispensationCorrect() {
    val medicDsp =
        ErxMedicationDispenseBuilder.forKvnr(KVNR.from("X110411319"))
            .dosageInstruction("1-0-0-0")
            .whenHandedOver(testDate_22_01_2025)
            .wasSubstituted(false)
            .medication(getMedication())
            .performerId("urn:uuid:151f1697-7512-4e21-9466-1b75207475d8")
            .prescriptionId("160.153.303.257.459")
            .status(MedicationDispense.MedicationDispenseStatus.COMPLETED)
            .build();

    val step = emlMedicationDispenseMapsTo(medicDsp);
    assertDoesNotThrow(() -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldVerifyMedicationCodingsInEmlDispensationCorrectWithSwitchedMedicationCodings() {
    val coding1 =
        new Coding(DeBasisProfilCodeSystem.ATC.getCanonicalUrl(), "M01AE099111", "Ibuprof");

    val multiCodingDispensation =
        fhir.decode(
            EpaOpProvideDispensation.class,
            ResourceLoader.readFileFromResource(
                "fhir/valid/parameters/Parameters-example-epa-op-provide-dispensation-erp-input-parameters-1.json"));
    multiCodingDispensation.getEpaMedication().getCode().getCoding().add(coding1);
    val medication = new GemErpMedication();
    medication.getCode().getCoding().add(coding1);
    medication
        .getCode()
        .getCoding()
        .add(new Coding(DeBasisProfilCodeSystem.ATC.getCanonicalUrl(), "M01AE01", "Ibuprofen"));
    medication
        .getCode()
        .getCoding()
        .add(
            DeBasisProfilCodeSystem.PZN
                .asCoding("10019621")
                .setDisplay("IBU-ratiopharm 400mg akut Schmerztabletten"));

    val step = emlMedicationCodingsMapsTo(medication);
    assertDoesNotThrow(() -> step.apply(multiCodingDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationDispenseInEmlDispensationWithWrongKVNR() {
    val medicDsp =
        ErxMedicationDispenseBuilder.forKvnr(KVNR.from("X1111111111"))
            .dosageInstruction("1-0-0-0")
            .whenHandedOver(testDate_22_01_2025)
            .wasSubstituted(false)
            .status(MedicationDispense.MedicationDispenseStatus.COMPLETED)
            .medication(getMedication())
            .performerId("urn:uuid:151f1697-7512-4e21-9466-1b75207475d8")
            .prescriptionId("160.153.303.257.459")
            .build();

    val step = emlMedicationDispenseMapsTo(medicDsp);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationDispenseInEmlDispensationWithWrongDosageInstruction() {
    val medicDsp =
        ErxMedicationDispenseBuilder.forKvnr(KVNR.from("X110411319"))
            .dosageInstruction("1-0-1-6")
            .whenHandedOver(testDate_22_01_2025)
            .wasSubstituted(false)
            .status(MedicationDispense.MedicationDispenseStatus.COMPLETED)
            .medication(getMedication())
            .performerId("urn:uuid:151f1697-7512-4e21-9466-1b75207475d8")
            .prescriptionId("160.153.303.257.459")
            .build();

    val step = emlMedicationDispenseMapsTo(medicDsp);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationDispenseInEmlDispensationWithWrongHandedOver() {
    val medicDsp =
        ErxMedicationDispenseBuilder.forKvnr(KVNR.from("X110411319"))
            .dosageInstruction("1-0-0-0")
            .whenHandedOver(new Date(1))
            .wasSubstituted(false)
            .status(MedicationDispense.MedicationDispenseStatus.COMPLETED)
            .medication(getMedication())
            .performerId("urn:uuid:151f1697-7512-4e21-9466-1b75207475d8")
            .prescriptionId("160.153.303.257.459")
            .build();

    val step = emlMedicationDispenseMapsTo(medicDsp);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationDispenseInEmlDispensationWithWrongSubstitution() {
    val medicDsp =
        ErxMedicationDispenseBuilder.forKvnr(KVNR.from("X110411319"))
            .dosageInstruction("1-0-0-0")
            .whenHandedOver(testDate_22_01_2025)
            .wasSubstituted(true)
            .status(MedicationDispense.MedicationDispenseStatus.COMPLETED)
            .medication(getMedication())
            .performerId("urn:uuid:151f1697-7512-4e21-9466-1b75207475d8")
            .prescriptionId("160.153.303.257.459")
            .build();

    val step = emlMedicationDispenseMapsTo(medicDsp);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationDispenseInEmlDispensationWithWrongStatus() {
    val medicDsp =
        ErxMedicationDispenseBuilder.forKvnr(KVNR.from("X110411319"))
            .dosageInstruction("1-0-0-0")
            .whenHandedOver(testDate_22_01_2025)
            .wasSubstituted(false)
            .status(MedicationDispense.MedicationDispenseStatus.PREPARATION)
            .medication(getMedication())
            .performerId("urn:uuid:151f1697-7512-4e21-9466-1b75207475d8")
            .prescriptionId("160.153.303.257.459")
            .build();

    val step = emlMedicationDispenseMapsTo(medicDsp);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldVerifyMedicationDispenseInEmlDispensationWithMergedDosageInstructions() {
    val multiDosageInstructionDispensation =
        fhir.decode(
            EpaOpProvideDispensation.class,
            ResourceLoader.readFileFromResource(
                "fhir/valid/parameters/Parameters-example-epa-op-provide-dispensation-erp-input-parameters-1.json"));
    multiDosageInstructionDispensation
        .getEpaMedicationDispense()
        .getDosageInstruction()
        .getFirst()
        .setText("doasge.text; dosage.patientinstruction");

    val medicDsp =
        ErxMedicationDispenseBuilder.forKvnr(KVNR.from("X110411319"))
            .version(ErpWorkflowVersion.V1_5)
            .dosageInstruction("doasge.text")
            .patientInstruction("dosage.patientinstruction")
            .whenHandedOver(testDate_22_01_2025)
            .wasSubstituted(false)
            .status(MedicationDispense.MedicationDispenseStatus.COMPLETED)
            .medication(getMedication())
            .performerId("urn:uuid:151f1697-7512-4e21-9466-1b75207475d8")
            .prescriptionId("160.153.303.257.459")
            .build();

    val step = emlMedicationDispenseMapsTo(medicDsp);
    assertDoesNotThrow(() -> step.apply(multiDosageInstructionDispensation));
  }

  @Test
  void shouldVerifyOrganisationSmcbIdInEmlDispensationCorrect() {
    val step = emlOrganisationHasSMCBTelematikId(TelematikID.from("9-2.58.00000040"));
    assertDoesNotThrow(() -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyOrganisationSmcbIdInEmlDispensation() {
    val step = emlOrganisationHasSMCBTelematikId(TelematikID.from("91-2.123.123456789"));
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void EmlDoesNotContainAnythingWithEmptyList() {
    List<EpaOpProvideDispensation> emptyList = List.of();

    VerificationStep<List<EpaOpProvideDispensation>> verificationStep =
        EpaOpProvideDispensationVerifier.emlDoesNotContainAnything();

    Predicate<List<EpaOpProvideDispensation>> predicate = verificationStep.getPredicate();

    assertTrue(predicate.test(emptyList), "Expected verification step to pass for an empty list");
  }

  @Test
  void EmlDoesNotContainAnythingWithNonEmptyList() {
    List<EpaOpProvideDispensation> nonEmptyList =
        List.of(new EpaOpProvideDispensation(), new EpaOpProvideDispensation());

    VerificationStep<List<EpaOpProvideDispensation>> verificationStep =
        EpaOpProvideDispensationVerifier.emlDoesNotContainAnything();

    Predicate<List<EpaOpProvideDispensation>> predicate = verificationStep.getPredicate();

    assertFalse(
        predicate.test(nonEmptyList), "Expected verification step to fail for a non-empty list");
  }

  @Test
  void shouldValidateEpaMedicationCategoryCorrect() {
    val step = emlMedicationHasCategory(MedicationCategory.C_00);
    assertDoesNotThrow(() -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shoulThrowWhiledValidateEpaMedicationCategoryCorrect() {
    val step = emlMedicationHasCategory(MedicationCategory.C_01);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldValidateEpaMedicationRenderedDosageCorrect() {
    val dgmp =
        DosageDgMPBuilder.dosageBuilder(2, BmpDosiereinheit.MG)
            .timing(
                TimingBuilder.forRepeatComp()
                    .frequency(1)
                    .period(3, Timing.UnitsOfTime.D)
                    .timeOfDay("08:00:00")
                    .build())
            .build();

    val medDisp = ErxMedicationDispenseFaker.builder(ErpWorkflowVersion.V1_6).withDgmp(dgmp).fake();
    val step = emlMedDispenseHasEqualGeneratedDosageInstrWith(medDisp);
    assertDoesNotThrow(() -> step.apply(epaOpProvideDispensationFromMock));
  }

  @Test
  void shouldThrowWhileValidateEpaMedicationRenderedDosage() {
    val dgmp =
        DosageDgMPBuilder.dosageBuilder(3, BmpDosiereinheit.DOSIERBRIEFCHEN)
            .timing(
                TimingBuilder.forRepeatComp()
                    .frequency(1)
                    .period(3, Timing.UnitsOfTime.D)
                    .timeOfDay("08:00:00")
                    .build())
            .build();

    val medDisp = ErxMedicationDispenseFaker.builder(ErpWorkflowVersion.V1_6).withDgmp(dgmp).fake();
    val step = emlMedDispenseHasEqualGeneratedDosageInstrWith(medDisp);
    assertThrows(AssertionError.class, () -> step.apply(epaOpProvideDispensationFromMock));
  }

  @Test
  void shouldValidateEpaMedicationDosageTimingCorrect() {
    val dgmp =
        DosageDgMPBuilder.dosageBuilder(2, BmpDosiereinheit.MG)
            .timing(
                TimingBuilder.forRepeatComp()
                    .frequency(1)
                    .period(3, Timing.UnitsOfTime.D)
                    .timeOfDay("08:00:00")
                    .build())
            .build();

    val medDisp = ErxMedicationDispenseFaker.builder(ErpWorkflowVersion.V1_6).withDgmp(dgmp).fake();
    val step = provDispensationHasCorrectDosageDgMPComponent(medDisp);
    assertDoesNotThrow(() -> step.apply(epaOpProvideDispensationFromMock));
  }

  @Test
  void shouldThrowWhileValidateEpaMedicationDosageTimingPeriod() {
    val dgmp =
        DosageDgMPBuilder.dosageBuilder(2, BmpDosiereinheit.MG)
            .timing(
                TimingBuilder.forRepeatComp()
                    .frequency(1)
                    .period(4, Timing.UnitsOfTime.D)
                    .timeOfDay("08:00:00")
                    .build())
            .build();

    val medDisp = ErxMedicationDispenseFaker.builder(ErpWorkflowVersion.V1_6).withDgmp(dgmp).fake();
    val step = provDispensationHasCorrectDosageDgMPComponent(medDisp);
    assertThrows(AssertionError.class, () -> step.apply(epaOpProvideDispensationFromMock));
  }

  @Test
  void shouldThrowWhileValidateEpaMedicationDosageTimingFrequency() {
    val dgmp =
        DosageDgMPBuilder.dosageBuilder(2, BmpDosiereinheit.MG)
            .timing(
                TimingBuilder.forRepeatComp()
                    .frequency(2)
                    .period(3, Timing.UnitsOfTime.D)
                    .timeOfDay("08:00:00")
                    .build())
            .build();

    val medDisp = ErxMedicationDispenseFaker.builder(ErpWorkflowVersion.V1_6).withDgmp(dgmp).fake();
    val step = provDispensationHasCorrectDosageDgMPComponent(medDisp);
    assertThrows(AssertionError.class, () -> step.apply(epaOpProvideDispensationFromMock));
  }

  @Test
  void shouldThrowWhileValidateEpaMedicationDosageTimingPeriodUnity() {
    val dgmp =
        DosageDgMPBuilder.dosageBuilder(2, BmpDosiereinheit.MG)
            .timing(
                TimingBuilder.forRepeatComp()
                    .frequency(1)
                    .period(3, Timing.UnitsOfTime.WK)
                    .timeOfDay("08:00:00")
                    .build())
            .build();

    val medDisp = ErxMedicationDispenseFaker.builder(ErpWorkflowVersion.V1_6).withDgmp(dgmp).fake();
    val step = provDispensationHasCorrectDosageDgMPComponent(medDisp);
    assertThrows(AssertionError.class, () -> step.apply(epaOpProvideDispensationFromMock));
  }

  @Test
  void shouldVerifyDosageInstructionCorrect() {
    val step = provDispensationContainsDosageInstruction("1-0-0-0");
    assertDoesNotThrow(() -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyDosageInstructionInEmlDispensationWithWrongString() {
    val step = provDispensationContainsDosageInstruction("1-0-0-0-0-1");
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyDosageInstructionInEmlDispensationWithoutTextualDosage() {
    val step = provDispensationContainsDosageInstruction("1-0-0-0");
    assertThrows(AssertionError.class, () -> step.apply(epaOpProvideDispensationFromMock));
  }

  @Test
  void shouldThrowWhileVerifyMedicationCodingHasNoVersion() {
    val multiDosageInstructionDispensation =
        fhir.decode(
            EpaOpProvideDispensation.class,
            ResourceLoader.readFileFromResource(
                "fhir/valid/parameters/Parameters-example-epa-op-provide-dispensation-erp-input-parameters-1.json"));
    multiDosageInstructionDispensation
        .getEpaMedication()
        .getCode()
        .addCoding((ATC.from("123", "AtcCodeDisplay").asCoding()));

    val step = medicationInProvDispensationContainsAtcCodingWithVersion();
    assertThrows(AssertionError.class, () -> step.apply(multiDosageInstructionDispensation));
  }

  @Test
  void shouldVerifyMedicationCodingHasVersion() {
    val step = medicationInProvDispensationContainsAtcCodingWithVersion();
    assertDoesNotThrow(() -> step.apply(epaOpProvideDispensationFromMock));
  }

  @Test
  void shouldVerifyMedicationCodeCodingContainsVersion() {
    val manipulatedEpaOpProvideDispensation =
        fhir.decode(
            EpaOpProvideDispensation.class,
            ResourceLoader.readFileFromResource(
                "fhir/valid/parameters/1.3.0/epaOpProvDispenseInputFromEpaMock.json"));
    manipulatedEpaOpProvideDispensation.getParameter().getFirst().getPart().stream()
        .filter(part -> "medication".equals(part.getName()))
        .map(Parameters.ParametersParameterComponent::getResource)
        .filter(EpaMedication.class::isInstance)
        .map(EpaMedication.class::cast)
        .map(EpaMedication::getCode)
        .map(c -> c.addCoding(ATC.from("123", "AtcCodeDisplay").asCoding().setVersion("2025")))
        .toList();
    val step = emlMedicationDispenseCodeCodingVersionContains("2025");
    assertDoesNotThrow(() -> step.apply(manipulatedEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationCodeCodingContainsVersion1() {
    val manipulatedEpaOpProvideDispensation = epaOpProvideDispensationFromMock;
    val step = emlMedicationDispenseCodeCodingVersionContains("2025");
    assertDoesNotThrow(() -> step.apply(manipulatedEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationCodeCodingContainsVersion2() {
    val manipulatedEpaOpProvideDispensation =
        fhir.decode(
            EpaOpProvideDispensation.class,
            ResourceLoader.readFileFromResource(
                "fhir/valid/parameters/1.3.0/epaOpProvDispenseInputFromEpaMock.json"));
    manipulatedEpaOpProvideDispensation.getParameter().getFirst().getPart().stream()
        .filter(part -> "medication".equals(part.getName()))
        .map(Parameters.ParametersParameterComponent::getResource)
        .filter(EpaMedication.class::isInstance)
        .map(EpaMedication.class::cast)
        .map(EpaMedication::getCode)
        .map(c -> c.addCoding(ATC.from("123", "AtcCodeDisplay").asCoding()))
        .toList();
    val step = emlMedicationDispenseCodeCodingVersionContains("2025");
    assertThrows(AssertionError.class, () -> step.apply(manipulatedEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationCodeCodingContainsVersion3() {
    val manipulatedEpaOpProvideDispensation =
        fhir.decode(
            EpaOpProvideDispensation.class,
            ResourceLoader.readFileFromResource(
                "fhir/valid/parameters/1.3.0/epaOpProvDispenseInputFromEpaMock.json"));
    manipulatedEpaOpProvideDispensation.getParameter().getFirst().getPart().stream()
        .filter(part -> "medication".equals(part.getName()))
        .map(Parameters.ParametersParameterComponent::getResource)
        .filter(EpaMedication.class::isInstance)
        .map(EpaMedication.class::cast)
        .map(EpaMedication::getCode)
        .map(c -> c.addCoding(ATC.from("123", "AtcCodeDisplay").asCoding().setVersion("2026")))
        .toList();
    val step = emlMedicationDispenseCodeCodingVersionContains("2025");
    assertThrows(AssertionError.class, () -> step.apply(manipulatedEpaOpProvideDispensation));
  }

  @Test
  void shouldVerifyMedicationIngredientCodingContainsAtcVersion() {
    val manipulatedEpaOpProvideDispensation =
        fhir.decode(
            EpaOpProvideDispensation.class,
            ResourceLoader.readFileFromResource(
                "fhir/valid/parameters/1.3.0/epaOpProvDispenseInputFromEpaMock.json"));
    manipulatedEpaOpProvideDispensation.getParameter().getFirst().getPart().stream()
        .filter(part -> "medication".equals(part.getName()))
        .map(Parameters.ParametersParameterComponent::getResource)
        .filter(EpaMedication.class::isInstance)
        .map(EpaMedication.class::cast)
        .map(EpaMedication::getIngredientFirstRep)
        .map(EpaMedication.MedicationIngredientComponent::getItemCodeableConcept)
        .findFirst()
        .ifPresent(
            codeableConcept ->
                codeableConcept.setCoding(
                    List.of(ATC.from("123", "AtcCodeDisplay").asCoding().setVersion("2025"))));
    val step = emlMedicationIngredientAtcCodingVersionContains(2025);
    assertDoesNotThrow(() -> step.apply(manipulatedEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationIngredientCodingContainsVersion() {
    val manipulatedEpaOpProvideDispensation = epaOpProvideDispensationFromMock;
    manipulatedEpaOpProvideDispensation.getParameter().getFirst().getPart().stream()
        .filter(part -> "medication".equals(part.getName()))
        .map(Parameters.ParametersParameterComponent::getResource)
        .filter(Medication.class::isInstance)
        .map(EpaMedication.class::cast)
        .map(EpaMedication::getIngredientFirstRep)
        .map(EpaMedication.MedicationIngredientComponent::getItemCodeableConcept)
        .findFirst()
        .ifPresent(
            codeableConcept ->
                codeableConcept.setCoding(
                    List.of(ATC.from("123", "AtcCodeDisplay").asCoding().setVersion("2026"))));

    val step = emlMedicationIngredientAtcCodingVersionContains(2025);
    assertThrows(AssertionError.class, () -> step.apply(manipulatedEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationIngredientCodingContainsVersion1() {
    val manipulatedEpaOpProvideDispensation = epaOpProvideDispensationFromMock;
    manipulatedEpaOpProvideDispensation.getParameter().getFirst().getPart().stream()
        .filter(part -> "medication".equals(part.getName()))
        .map(Parameters.ParametersParameterComponent::getResource)
        .filter(EpaMedication.class::isInstance)
        .map(EpaMedication.class::cast)
        .map(EpaMedication::getIngredientFirstRep)
        .map(EpaMedication.MedicationIngredientComponent::getItemCodeableConcept)
        .findFirst()
        .ifPresent(
            codeableConcept ->
                codeableConcept.setCoding(List.of(ATC.from("123", "AtcCodeDisplay").asCoding())));
    val step = emlMedicationIngredientAtcCodingVersionContains(2025);
    assertThrows(AssertionError.class, () -> step.apply(manipulatedEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationIngredientCodingContainsNoAtc() {
    val manipulatedEpaOpProvideDispensation = epaOpProvideDispensationFromMock;
    manipulatedEpaOpProvideDispensation.getParameter().getFirst().getPart().stream()
        .filter(part -> "medication".equals(part.getName()))
        .map(Parameters.ParametersParameterComponent::getResource)
        .filter(EpaMedication.class::isInstance)
        .map(EpaMedication.class::cast)
        .map(EpaMedication::getIngredientFirstRep)
        .map(EpaMedication.MedicationIngredientComponent::getItemCodeableConcept)
        .findFirst()
        .ifPresent(codeableConcept -> codeableConcept.setCoding(List.of()));
    val step = emlMedicationIngredientAtcCodingVersionContains(2025);
    assertThrows(AssertionError.class, () -> step.apply(manipulatedEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationIngredientCodingContainsVersion2() {
    val step = emlMedicationIngredientAtcCodingVersionContains(2025);
    assertThrows(AssertionError.class, () -> step.apply(epaOpProvideDispensationFromMock));
  }

  @Test
  void shouldVerifyMedicationDispenseStatusIsCompletedCorrect() {
    val step = emlMedicationDispenseStatusIsCompleted();
    assertDoesNotThrow(() -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldThrowWhileVerifyMedicationDispenseStatusIsNotCompleted() {
    val notCompletedDispensation =
        fhir.decode(
            EpaOpProvideDispensation.class,
            ResourceLoader.readFileFromResource(
                "fhir/valid/parameters/Parameters-example-epa-op-provide-dispensation-erp-input-parameters-1.json"));
    notCompletedDispensation
        .getEpaMedicationDispense()
        .setStatus(MedicationDispense.MedicationDispenseStatus.PREPARATION);

    val step = emlMedicationDispenseStatusIsCompleted();
    assertThrows(AssertionError.class, () -> step.apply(notCompletedDispensation));
  }

  @Test
  void shouldThrowWhileVerifyOrganizationCountryCodeMapsToWrongCode() {
    val wrongCountryCode =
        new Coding("http://fhir.de/CodeSystem/iso/ext-country-code", "FR", "Frankreich");
    val step = emlOrganizationCountryCodeMapsTo(wrongCountryCode);
    assertThrows(AssertionError.class, () -> step.apply(validEpaOpProvideDispensation));
  }

  @Test
  void shouldVerifyCodingVersionInContainedMedications() {
    val epaOpProvideDispensInputParam = new EpaOpProvideDispensation();
    epaOpProvideDispensInputParam.setId("b4fdbf2f-6c32-424b-a2be-310e8af438fa");
    epaOpProvideDispensInputParam
        .getMeta()
        .addProfile(EpaMedicationStructDef.EPA_OP_PROVIDE_DISPENSATION.getCanonicalUrl());

    val rxDispensation = epaOpProvideDispensInputParam.addParameter().setName("rxDispensation");
    rxDispensation.addPart().setName("medication").setResource(buildEpaKpgMedication(true));

    val step =
        emlKpgMedicationHasContainedMedicationWithAtcCodingAndVersion(2026, ErpBfd.B_FD_1754);
    assertDoesNotThrow(() -> step.apply(epaOpProvideDispensInputParam));
  }

  @Test
  void shouldThrowWhileVerifyCodingVersionInContainedMedications() {
    val epaOpProvideDispensInputParam = new EpaOpProvideDispensation();
    epaOpProvideDispensInputParam.setId("b4fdbf2f-6c32-424b-a2be-310e8af438fa");
    epaOpProvideDispensInputParam
        .getMeta()
        .addProfile(EpaMedicationStructDef.EPA_OP_PROVIDE_DISPENSATION.getCanonicalUrl());

    val rxDispensation = epaOpProvideDispensInputParam.addParameter().setName("rxDispensation");
    rxDispensation.addPart().setName("medication").setResource(buildEpaKpgMedication(true));

    val failingStep =
        emlKpgMedicationHasContainedMedicationWithAtcCodingAndVersion(2025, ErpBfd.B_FD_1754);
    assertThrows(AssertionError.class, () -> failingStep.apply(epaOpProvideDispensInputParam));
  }

  @Test
  void shouldThrowWhileVerifyMissingAtcCodingInContainedMedications() {
    val epaOpProvideDispensInputParam = new EpaOpProvideDispensation();
    epaOpProvideDispensInputParam.setId("b4fdbf2f-6c32-424b-a2be-310e8af438fa");
    epaOpProvideDispensInputParam
        .getMeta()
        .addProfile(EpaMedicationStructDef.EPA_OP_PROVIDE_DISPENSATION.getCanonicalUrl());

    val rxDispensation = epaOpProvideDispensInputParam.addParameter().setName("rxDispensation");
    val epaMed = buildEpaKpgMedication(false);
    epaMed.getContainedPharmaceuticalProducts().forEach(med -> med.setCode(null));

    rxDispensation.addPart().setName("medication").setResource(epaMed);

    val failingStep =
        emlKpgMedicationHasContainedMedicationWithAtcCodingAndVersion(2025, ErpBfd.B_FD_1754);
    assertThrows(AssertionError.class, () -> failingStep.apply(epaOpProvideDispensInputParam));
  }

  @Test
  void shouldThrowWhileVerifyCodingWithoutVersionInContainedMedications() {
    val epaOpProvideDispensInputParam = new EpaOpProvideDispensation();
    epaOpProvideDispensInputParam.setId("b4fdbf2f-6c32-424b-a2be-310e8af438fa");
    epaOpProvideDispensInputParam
        .getMeta()
        .addProfile(EpaMedicationStructDef.EPA_OP_PROVIDE_DISPENSATION.getCanonicalUrl());

    val rxDispensation = epaOpProvideDispensInputParam.addParameter().setName("rxDispensation");
    rxDispensation.addPart().setName("medication").setResource(buildEpaKpgMedication(false));

    val failingStep =
        emlKpgMedicationHasContainedMedicationWithAtcCodingAndVersion(2025, ErpBfd.B_FD_1754);
    assertThrows(AssertionError.class, () -> failingStep.apply(epaOpProvideDispensInputParam));
  }

  @Test
  void shouldVerifyCodingVersionInIngredientOfContainedMedications() {
    val epaOpProvideDispensInputParam = new EpaOpProvideDispensation();
    epaOpProvideDispensInputParam.setId("b4fdbf2f-6c32-424b-a2be-310e8af438fa");
    epaOpProvideDispensInputParam
        .getMeta()
        .addProfile(EpaMedicationStructDef.EPA_OP_PROVIDE_DISPENSATION.getCanonicalUrl());

    val rxDispensation = epaOpProvideDispensInputParam.addParameter().setName("rxDispensation");
    rxDispensation
        .addPart()
        .setName("medication")
        .setResource(buildEpaKpgMedicationWithIngredient(true));

    val step =
        emlKpgMedicationHasContainedMedicationWithAtcCodingAndVersionInIngredient(
            2026, ErpBfd.B_FD_1754);
    assertDoesNotThrow(() -> step.apply(epaOpProvideDispensInputParam));
  }

  @Test
  void shouldThrowWhileVerifyCodingVersionInIngredientOfContainedMedications() {
    val epaOpProvideDispensInputParam = new EpaOpProvideDispensation();
    epaOpProvideDispensInputParam.setId("b4fdbf2f-6c32-424b-a2be-310e8af438fa");
    epaOpProvideDispensInputParam
        .getMeta()
        .addProfile(EpaMedicationStructDef.EPA_OP_PROVIDE_DISPENSATION.getCanonicalUrl());

    val rxDispensation = epaOpProvideDispensInputParam.addParameter().setName("rxDispensation");
    rxDispensation
        .addPart()
        .setName("medication")
        .setResource(buildEpaKpgMedicationWithIngredient(true));

    val failingStep =
        emlKpgMedicationHasContainedMedicationWithAtcCodingAndVersionInIngredient(
            2025, ErpBfd.B_FD_1754);
    assertThrows(AssertionError.class, () -> failingStep.apply(epaOpProvideDispensInputParam));
  }

  @Test
  void shouldThrowWhileVerifyMissingIngredientInContainedMedications() {
    val epaOpProvideDispensInputParam = new EpaOpProvideDispensation();
    epaOpProvideDispensInputParam.setId("b4fdbf2f-6c32-424b-a2be-310e8af438fa");
    epaOpProvideDispensInputParam
        .getMeta()
        .addProfile(EpaMedicationStructDef.EPA_OP_PROVIDE_DISPENSATION.getCanonicalUrl());

    val rxDispensation = epaOpProvideDispensInputParam.addParameter().setName("rxDispensation");
    val epaMed = buildEpaKpgMedicationWithIngredient(true);
    epaMed.getContainedPharmaceuticalProducts().forEach(med -> med.setIngredient(null));

    rxDispensation.addPart().setName("medication").setResource(epaMed);

    val failingStep =
        emlKpgMedicationHasContainedMedicationWithAtcCodingAndVersionInIngredient(
            2026, ErpBfd.B_FD_1754);
    assertThrows(AssertionError.class, () -> failingStep.apply(epaOpProvideDispensInputParam));
  }

  @Test
  void shouldThrowWhileVerifyMissingIngredientCodingInContainedMedications() {
    val epaOpProvideDispensInputParam = new EpaOpProvideDispensation();
    epaOpProvideDispensInputParam.setId("b4fdbf2f-6c32-424b-a2be-310e8af438fa");
    epaOpProvideDispensInputParam
        .getMeta()
        .addProfile(EpaMedicationStructDef.EPA_OP_PROVIDE_DISPENSATION.getCanonicalUrl());

    val rxDispensation = epaOpProvideDispensInputParam.addParameter().setName("rxDispensation");
    val epaMed = buildEpaKpgMedicationWithIngredient(true);
    epaMed
        .getContainedPharmaceuticalProducts()
        .forEach(med -> med.getIngredientFirstRep().setItem(new CodeableConcept()));

    rxDispensation.addPart().setName("medication").setResource(epaMed);

    val failingStep =
        emlKpgMedicationHasContainedMedicationWithAtcCodingAndVersionInIngredient(
            2026, ErpBfd.B_FD_1754);
    assertThrows(AssertionError.class, () -> failingStep.apply(epaOpProvideDispensInputParam));
  }

  @Test
  void shouldThrowWhileVerifyIngredientCodingWithoutVersionInContainedMedications() {
    val epaOpProvideDispensInputParam = new EpaOpProvideDispensation();
    epaOpProvideDispensInputParam.setId("b4fdbf2f-6c32-424b-a2be-310e8af438fa");
    epaOpProvideDispensInputParam
        .getMeta()
        .addProfile(EpaMedicationStructDef.EPA_OP_PROVIDE_DISPENSATION.getCanonicalUrl());

    val rxDispensation = epaOpProvideDispensInputParam.addParameter().setName("rxDispensation");
    rxDispensation
        .addPart()
        .setName("medication")
        .setResource(buildEpaKpgMedicationWithIngredient(false));

    val failingStep =
        emlKpgMedicationHasContainedMedicationWithAtcCodingAndVersionInIngredient(
            2026, ErpBfd.B_FD_1754);
    assertThrows(AssertionError.class, () -> failingStep.apply(epaOpProvideDispensInputParam));
  }

  private static EpaMedication buildEpaKpgMedicationWithIngredient(boolean withVersion) {
    val med = buildEpaKpgMedication(withVersion);
    med.getContainedPharmaceuticalProducts()
        .forEach(
            contained -> {
              val coding =
                  new Coding()
                      .setSystem(DeBasisProfilCodeSystem.ATC.getCanonicalUrl())
                      .setCode("A10BA02");
              if (withVersion) {
                coding.setVersion("2026");
              }
              contained.addIngredient().setItem(new CodeableConcept().addCoding(coding));
            });
    return med;
  }

  private static EpaMedication buildEpaKpgMedication(boolean withVersion) {
    val contained1 =
        buildContainedPharmaceuticalProduct(
            "95443e05-0a7e-455b-8aea-1d9ce9ad88a2", "86751942", withVersion);
    val contained2 =
        buildContainedPharmaceuticalProduct(
            "fd9cce03-9873-4417-b676-9c396e6ad74b", "58764129", withVersion);

    val med = new EpaMedication();
    med.setId("21e8f72c-b27e-488e-b004-0a4c04671ca0");
    med.getMeta().addProfile(EpaMedicationStructDef.EPA_MEDICATION.getCanonicalUrl());
    med.addContained(contained1);
    med.addContained(contained2);
    med.addExtension(EpaMedicationStructDef.VACCINE_EXT.asBooleanExtension(false));

    return med;
  }

  private static EpaMedication buildContainedPharmaceuticalProduct(
      String id, String atcCode, boolean withVersion) {
    val contained = new EpaMedication();
    contained.setId(id);
    contained.getMeta().addProfile(EpaMedicationStructDef.PHARMACEUTICAL_PROD.getCanonicalUrl());
    contained
        .getCode()
        .addCoding()
        .setSystem(DeBasisProfilCodeSystem.ATC.getCanonicalUrl())
        .setCode(atcCode);
    if (withVersion) {
      contained.getCode().getCodingFirstRep().setVersion("2026");
    }
    return contained;
  }
}
