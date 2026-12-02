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

package de.gematik.test.trezept.integration;

import static de.gematik.test.core.expectations.verifier.ErpResponseVerifier.returnCode;
import static de.gematik.test.core.expectations.verifier.OperationOutcomeVerifier.operationOutcomeContainsInDiagnostics;
import static de.gematik.test.core.expectations.verifier.tprescriptionverifier.CarbonCopyVerifier.compareDosageDgMPsInDispAndCarbCopy;

import de.gematik.bbriccs.fhir.de.value.ASK;
import de.gematik.bbriccs.fhir.de.value.PZN;
import de.gematik.bbriccs.konnektor.SoftKonVerifier;
import de.gematik.test.core.annotations.Actor;
import de.gematik.test.core.annotations.TestcaseId;
import de.gematik.test.core.expectations.requirements.ErpAfos;
import de.gematik.test.erezept.ErpTest;
import de.gematik.test.erezept.actions.*;
import de.gematik.test.erezept.actions.trezept.RetrieveCarbonCopy;
import de.gematik.test.erezept.actions.trezept.VerifyTRegisterCarbonCopy;
import de.gematik.test.erezept.actions.trezept.VerifyTRegisterCarbonCopyUsingStructureMaps;
import de.gematik.test.erezept.actors.DoctorActor;
import de.gematik.test.erezept.actors.GemaTestActor;
import de.gematik.test.erezept.actors.PatientActor;
import de.gematik.test.erezept.actors.PharmacyActor;
import de.gematik.test.erezept.common.screenplay.abilities.UseTheErpClient;
import de.gematik.test.erezept.eml.fhir.builder.componentbuilder.dgmp.DosageDgMPBuilder;
import de.gematik.test.erezept.eml.fhir.builder.componentbuilder.dgmp.TimingBuilder;
import de.gematik.test.erezept.eml.fhir.builder.componentbuilder.dgmp.UnitsOfTimeDE;
import de.gematik.test.erezept.eml.fhir.r4.dgmp.DosageDgMP;
import de.gematik.test.erezept.eml.fhir.valuesets.BmpDosiereinheit;
import de.gematik.test.erezept.eml.fhir.valuesets.EpaDrugCategory;
import de.gematik.test.erezept.fhir.builder.erp.GemErpMedicationCompoundingBuilder;
import de.gematik.test.erezept.fhir.builder.kbv.KbvErpBundleFaker;
import de.gematik.test.erezept.fhir.builder.kbv.KbvErpMedicationCompoundingFaker;
import de.gematik.test.erezept.fhir.builder.kbv.KbvErpMedicationPZNFaker;
import de.gematik.test.erezept.fhir.builder.kbv.KbvIngredientComponentBuilder;
import de.gematik.test.erezept.fhir.r4.erp.ErxMedicationDispense;
import de.gematik.test.erezept.fhir.r4.erp.GemCloseOperationParameters;
import de.gematik.test.erezept.fhir.r4.kbv.KbvErpBundle;
import de.gematik.test.erezept.fhir.valuesets.MedicationCategory;
import de.gematik.test.fuzzing.core.FuzzingMutator;
import de.gematik.test.fuzzing.core.NamedEnvelope;
import java.util.LinkedList;
import java.util.List;
import lombok.val;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.hl7.fhir.r4.model.Medication;
import org.hl7.fhir.r4.model.Quantity;
import org.hl7.fhir.r4.model.Timing.DayOfWeek;
import org.hl7.fhir.r4.model.Timing.EventTiming;
import org.hl7.fhir.r4.model.Timing.UnitsOfTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(SerenityJUnit5Extension.class)
@DisplayName("Dispense T-Rezept")
@Tag("TRezept")
class DispenseTRezeptIT extends ErpTest {

  @Actor(name = "Adelheid Ulmenwald")
  private DoctorActor doctor;

  @Actor(name = "Sina Hüllmann")
  private PatientActor sina;

  @Actor(name = "Am Flughafen")
  private PharmacyActor flughafen;

  private GemaTestActor tRegisterChecker;

  @BeforeEach
  void setup() {
    tRegisterChecker = new GemaTestActor("TRegisterChecker");
    this.config.equipWithTPrescriptionMockClient(tRegisterChecker);
  }

  @Test
  @TestcaseId("ERP_DISPENSE_TREZEPT_01_A")
  @DisplayName("Die Abgabe eines T-Rezepts erzeugt Digitalen Durchschlag im T-Register")
  void shouldCreateDigitalCarbonCopyAfterSuccessfulClose() {

    val kbvErpBundleFaker =
        KbvErpBundleFaker.builder().withMedication(KbvErpMedicationPZNFaker.asTPrescription());

    val task =
        doctor
            .performs(
                IssuePrescription.forPatient(sina).asTPrescription(kbvErpBundleFaker.toBuilder()))
            .getExpectedResponse();

    val accept = flughafen.performs(AcceptPrescription.forTheTask(task)).getExpectedResponse();

    val closeInteraction = flughafen.performs(ClosePrescription.acceptedWith(accept));

    flughafen.attemptsTo(
        Verify.that(closeInteraction)
            .withExpectedType()
            .hasResponseWith(returnCode(200))
            .isCorrect());

    val medDisp =
        sina.performs(GetMedicationDispense.fromPerformer(flughafen.getTelematikId()))
            .getExpectedResponse();
    val logs = tRegisterChecker.asksFor(RetrieveCarbonCopy.forTask(task));

    tRegisterChecker.attemptsTo(
        VerifyTRegisterCarbonCopy.from(logs, task.getPrescriptionId(), medDisp, false));
  }

  @Tag("StructureMap")
  @Test
  @TestcaseId("ERP_DISPENSE_TREZEPT_01_B")
  @DisplayName("Die Abgabe eines T-Rezepts erzeugt Digitalen Durchschlag im T-Register")
  void shouldCreateDigitalCarbonCopyAfterSuccessfulCloseAndCompareWithStructureMaps() {

    val kbvErpBundleFaker =
        KbvErpBundleFaker.builder().withMedication(KbvErpMedicationPZNFaker.asTPrescription());

    val task =
        doctor
            .performs(
                IssuePrescription.forPatient(sina).asTPrescription(kbvErpBundleFaker.toBuilder()))
            .getExpectedResponse();

    val accept = flughafen.performs(AcceptPrescription.forTheTask(task)).getExpectedResponse();

    val taskAccepted = accept.getSignedKbvBundle();
    val kbvBundleAccepted = SoftKonVerifier.parse(taskAccepted).getDocument();
    val kbvBundle =
        doctor
            .abilityTo(UseTheErpClient.class)
            .getFhir()
            .decode(KbvErpBundle.class, kbvBundleAccepted);

    val closeInteraction = flughafen.performs(ClosePrescription.acceptedWith(accept));

    flughafen.attemptsTo(
        Verify.that(closeInteraction)
            .withExpectedType()
            .hasResponseWith(returnCode(200))
            .isCorrect());

    val medDisp =
        sina.performs(GetMedicationDispense.fromPerformer(flughafen.getTelematikId()))
            .getExpectedResponse();
    val logs = tRegisterChecker.asksFor(RetrieveCarbonCopy.forTask(task));

    tRegisterChecker.attemptsTo(
        VerifyTRegisterCarbonCopyUsingStructureMaps.from(
            logs, task.getPrescriptionId(), medDisp, false, task, kbvBundle, flughafen));
  }

  @Test
  @TestcaseId("ERP_DISPENSE_TREZEPT_02")
  @DisplayName(
      "Abgabe eines E-T-Rezepts ohne MedicationReference in Dispense Resource soll nicht angenommen"
          + " werden")
  void shouldRejectCloseWithoutMedicationReferenceInDispense() {
    val kbvErpBundleFaker =
        KbvErpBundleFaker.builder().withMedication(KbvErpMedicationPZNFaker.asTPrescription());

    val task =
        doctor
            .performs(
                IssuePrescription.forPatient(sina).asTPrescription(kbvErpBundleFaker.toBuilder()))
            .getExpectedResponse();

    val accept = flughafen.performs(AcceptPrescription.forTheTask(task)).getExpectedResponse();

    NamedEnvelope<FuzzingMutator<ErxMedicationDispense>> removeMedicationReferenceInDispense =
        NamedEnvelope.of(
            "Remove MedicationReference", medDispense -> medDispense.setMedication(null));

    val closeResponse =
        flughafen.performs(
            ClosePrescription.alternative()
                .withResourceManipulator(removeMedicationReferenceInDispense)
                .acceptedWith(accept));

    flughafen.attemptsTo(
        Verify.that(closeResponse)
            .withOperationOutcome()
            .hasResponseWith(returnCode(400))
            .and(
                operationOutcomeContainsInDiagnostics(
                    "This element is not expected. Expected is one of ("
                        + " {http://hl7.org/fhir}statusReasonCodeableConcept,"
                        + " {http://hl7.org/fhir}statusReasonReference,"
                        + " {http://hl7.org/fhir}category,"
                        + " {http://hl7.org/fhir}medicationCodeableConcept,"
                        + " {http://hl7.org/fhir}medicationReference ).",
                    ErpAfos.A_26002_02))
            .isCorrect());
  }

  @Test
  @TestcaseId("ERP_DISPENSE_TREZEPT_03")
  @DisplayName(
      "Abgabe eines E-T-Rezepts ohne MedicationDispense Ressource im Close Objekt"
          + " (GemCloseOperationParameters)")
  void shouldRejectCloseWithoutMedicationDispense() {
    val kbvErpBundleFaker =
        KbvErpBundleFaker.builder().withMedication(KbvErpMedicationPZNFaker.asTPrescription());

    val task =
        doctor
            .performs(
                IssuePrescription.forPatient(sina).asTPrescription(kbvErpBundleFaker.toBuilder()))
            .getExpectedResponse();

    val accept = flughafen.performs(AcceptPrescription.forTheTask(task)).getExpectedResponse();

    NamedEnvelope<FuzzingMutator<GemCloseOperationParameters>> removeDispensesation =
        NamedEnvelope.of(
            "Remove Dispensation",
            closeOperationParameters ->
                closeOperationParameters.getParameter().stream()
                    .findFirst()
                    .ifPresent(
                        param -> param.getPart().get(0).setPart(List.of()).setResource(null)));

    val closeResponse =
        flughafen.performs(
            ClosePrescription.alternative()
                .withCloseResourceManipulator(removeDispensesation)
                .acceptedWith(accept));

    flughafen.attemptsTo(
        Verify.that(closeResponse)
            .withOperationOutcome()
            .hasResponseWith(returnCode(400))
            .and(
                operationOutcomeContainsInDiagnostics(
                    "Resource not found in parameter part", ErpAfos.A_26002_02))
            .isCorrect());
  }

  @Test
  @TestcaseId("ERP_DISPENSE_TREZEPT_04")
  @DisplayName(
      "Abgabe eines E-T-Rezepts und Überprüfung, ob der AccessToken aus dem T-Register in der an"
          + " die BfArm gesendeten Request enthalten ist")
  void shouldSendAccessTokenFromTRegisterAfterSuccessfulClose() {

    val kbvErpBundleFaker =
        KbvErpBundleFaker.builder().withMedication(KbvErpMedicationPZNFaker.asTPrescription());

    val task =
        doctor
            .performs(
                IssuePrescription.forPatient(sina).asTPrescription(kbvErpBundleFaker.toBuilder()))
            .getExpectedResponse();

    val accept = flughafen.performs(AcceptPrescription.forTheTask(task)).getExpectedResponse();

    flughafen.performs(ClosePrescription.acceptedWith(accept)).getExpectedResponse();

    val logs = tRegisterChecker.asksFor(RetrieveCarbonCopy.forTask(task));

    tRegisterChecker.attemptsTo(
        VerifyTRegisterCarbonCopy.from(
            logs,
            task.getPrescriptionId(),
            null,
            true) //  .checkPresenceAccessToken() innerhalb VerifyTRegisterCarbonCopy
        );
  }

  @Tag("B_FD-1706")
  @Test
  @TestcaseId("ERP_DISPENSE_TREZEPT_04")
  @DisplayName(
      "Abgabe eines E-T-Rezepts und Überprüfung, ob der AccessToken aus dem T-Register in der an"
          + " die BfArm gesendeten Request enthalten ist")
  void shouldMapCodingInContainedMedicationIngredientCorrect() {

    val kbvErpBundleFaker =
        KbvErpBundleFaker.builder()
            .withMedication(
                KbvErpMedicationCompoundingFaker.builder()
                    .withCategory(MedicationCategory.C_02)
                    .withVaccine(false)
                    .withMedicationIngredient(PZN.random(), "TestIngredient", "TestIngredientText")
                    .fake());

    val task =
        doctor
            .performs(
                IssuePrescription.forPatient(sina).asTPrescription(kbvErpBundleFaker.toBuilder()))
            .getExpectedResponse();

    val accept = flughafen.performs(AcceptPrescription.forTheTask(task)).getExpectedResponse();

    Medication.MedicationIngredientComponent ingredient =
        KbvIngredientComponentBuilder.builder()
            .ask(ASK.from("askCode"))
            .ingredientStrength(new Quantity(3), new Quantity(1), "ml")
            .darreichungsform("im Einer")
            .textInCoding("falls kein Code zur Hand hier was passendes rein schreiben")
            .build();

    ingredient
        .getItemCodeableConcept()
        .addCoding(PZN.random().asCoding().setDisplay("displayName"));
    val medCompounding =
        GemErpMedicationCompoundingBuilder.forCompounding()
            .ingredientComponent(ingredient)
            .category(EpaDrugCategory.C_02)
            .isVaccine(false)
            .build();

    flughafen.performs(
        ClosePrescription.alternative()
            .withAlternativeMedication(medCompounding)
            .acceptedWith(accept));

    val logs = tRegisterChecker.asksFor(RetrieveCarbonCopy.forTask(task));

    tRegisterChecker.attemptsTo(
        VerifyTRegisterCarbonCopy.from(
            logs,
            task.getPrescriptionId(),
            null,
            true) //  .checkPresenceAccessToken() innerhalb VerifyTRegisterCarbonCopy
        );
  }

  @Test
  @TestcaseId("ERP_DISPENSE_TREZEPT_05")
  @DisplayName("Abgabe eines E-T-Rezepts mit 10-DosagDgMP-Einträgen")
  void shouldMapCDosageDgMPToCarbonCopyCorrect() {
    val kbvErpBundleFaker =
        KbvErpBundleFaker.builder()
            .withMedication(KbvErpMedicationPZNFaker.asTPrescription())
            .withDosageDgmp(getBigDosage().subList(0, 10));

    val task =
        doctor
            .performs(
                IssuePrescription.forPatient(sina).asTPrescription(kbvErpBundleFaker.toBuilder()))
            .getExpectedResponse();

    val accept = flughafen.performs(AcceptPrescription.forTheTask(task)).getExpectedResponse();

    val closeInteraction = flughafen.performs(ClosePrescription.acceptedWith(accept));

    flughafen.attemptsTo(
        Verify.that(closeInteraction)
            .withExpectedType()
            .hasResponseWith(returnCode(200))
            .isCorrect());

    val medDisp =
        sina.performs(GetMedicationDispense.fromPerformer(flughafen.getTelematikId()))
            .getExpectedResponse();
    val logs = tRegisterChecker.asksFor(RetrieveCarbonCopy.forTask(task));

    tRegisterChecker.attemptsTo(
        VerifyTRegisterCarbonCopy.from(
            logs,
            task.getPrescriptionId(),
            medDisp,
            List.of(compareDosageDgMPsInDispAndCarbCopy(ErpAfos.A_27827, medDisp)),
            false));
  }

  @Tag("VeryBigDosageObject")
  @Test
  @TestcaseId("ERP_DISPENSE_TREZEPT_06")
  @DisplayName("Abgabe eines E-T-Rezepts mit 28-DosagDgMP-Einträgen")
  void shouldMapVeryBigDosageDgMPToCarbonCopyCorrect() {
    val kbvErpBundleFaker =
        KbvErpBundleFaker.builder()
            .withMedication(KbvErpMedicationPZNFaker.asTPrescription())
            .withDosageDgmp(getBigDosage());

    // becoming deleted if Backend is faster and Testcase becomes reactivated
    /* val parser = new FhirParser();
    val bundle = kbvErpBundleFaker.toBuilder().build();
    val start = Instant.now();
    val result = parser.validate(bundle);
    val stop = Instant.now();
    System.out.println(format("Dauer: {0} ms with result 'isValid': {1}", Duration.between(start, stop).toMillis(), result.isSuccessful()));

    // Dauer: 22.388 ms with result isValid: true
    // ErpWF Profile 1.6.4
    */

    val task =
        doctor
            .performs(
                IssuePrescription.forPatient(sina).asTPrescription(kbvErpBundleFaker.toBuilder()))
            .getExpectedResponse();

    val accept = flughafen.performs(AcceptPrescription.forTheTask(task)).getExpectedResponse();

    val closeInteraction = flughafen.performs(ClosePrescription.acceptedWith(accept));

    flughafen.attemptsTo(
        Verify.that(closeInteraction)
            .withExpectedType()
            .hasResponseWith(returnCode(200))
            .isCorrect());

    val medDisp =
        sina.performs(GetMedicationDispense.fromPerformer(flughafen.getTelematikId()))
            .getExpectedResponse();
    val logs = tRegisterChecker.asksFor(RetrieveCarbonCopy.forTask(task));

    tRegisterChecker.attemptsTo(
        VerifyTRegisterCarbonCopy.from(
            logs,
            task.getPrescriptionId(),
            medDisp,
            List.of(compareDosageDgMPsInDispAndCarbCopy(ErpAfos.A_27827, medDisp)),
            false));
  }

  private List<DosageDgMP> getBigDosage() {
    double boundDurationFromAnfErpTicket = 300;
    BmpDosiereinheit dosiereinheitStueck = BmpDosiereinheit.STUECK;
    UnitsOfTime periodUnitWeek = UnitsOfTime.WK;

    val dosageList = new LinkedList<DosageDgMP>();
    val days =
        List.of(
            DayOfWeek.MON,
            DayOfWeek.TUE,
            DayOfWeek.WED,
            DayOfWeek.THU,
            DayOfWeek.FRI,
            DayOfWeek.SAT,
            DayOfWeek.SUN);
    val timings = List.of(EventTiming.MORN, EventTiming.EVE, EventTiming.NOON, EventTiming.NIGHT);
    var valueCounter = 120;
    for (val dow : days) {
      for (val timing : timings) {
        val dosage =
            DosageDgMPBuilder.dosageBuilder(valueCounter++, dosiereinheitStueck)
                .timing(
                    TimingBuilder.forRepeatComp()
                        .boundsDuration(boundDurationFromAnfErpTicket, UnitsOfTimeDE.MONAT)
                        .period(1, periodUnitWeek)
                        .frequency(1)
                        .dayOfWeek(dow)
                        .when(timing)
                        .build())
                .build();

        dosageList.add(dosage);
      }
    }
    return dosageList;
  }
}
