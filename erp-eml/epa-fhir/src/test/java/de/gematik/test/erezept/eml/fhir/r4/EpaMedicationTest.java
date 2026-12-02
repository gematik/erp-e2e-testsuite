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

package de.gematik.test.erezept.eml.fhir.r4;

import static org.junit.jupiter.api.Assertions.*;

import de.gematik.bbriccs.fhir.de.DeBasisProfilCodeSystem;
import de.gematik.bbriccs.fhir.de.value.ASK;
import de.gematik.bbriccs.fhir.de.value.ATC;
import de.gematik.bbriccs.utils.ResourceLoader;
import de.gematik.test.erezept.eml.fhir.profile.EpaMedicationStructDef;
import de.gematik.test.erezept.eml.fhir.testutil.EpaFhirParsingTest;
import java.util.Optional;
import lombok.val;
import org.hl7.fhir.r4.model.CodeableConcept;
import org.hl7.fhir.r4.model.Medication;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class EpaMedicationTest extends EpaFhirParsingTest {

  private static final String MEDICATION_AS_STRING =
      ResourceLoader.readFileFromResource("fhir/forunittests/Medication-SumatripanMedication.json");
  private static final String ASK_MEDIC_AS_STRING =
      ResourceLoader.readFileFromResource(
          "fhir/forunittests/ASK-Medication-4f9ab221-0eef-4e46-a8a9-38302e0488b1.json");

  private static EpaMedication medication;
  private static EpaMedication askMedication;

  @BeforeAll
  static void setup() {
    medication = epaFhir.decode(EpaMedication.class, MEDICATION_AS_STRING);
    askMedication = epaFhir.decode(EpaMedication.class, ASK_MEDIC_AS_STRING);
  }

  @Test
  void shouldGetPzn() {
    assertTrue(medication.getPzn().isPresent());
    assertFalse(medication.getPzn().get().getValue().isEmpty());
  }

  @Test
  void shouldDeliverAsk() {
    val askNo = askMedication.getAsk();
    assertFalse(askNo.isEmpty());
  }

  @Test
  void shouldDeliverAtc() {
    val askNo = askMedication.getAtc();
    assertTrue(askNo.isPresent());
  }

  @Test
  void getPresIdentShouldWork() {
    val id = askMedication.getRxPrescriptionId();
    assertEquals("160.153.303.257.459_20250122", id.orElseThrow().getValue());
  }

  @Test
  void isVaccineShouldWorkWithoutVaccineExtension() {
    val epaMedication = new EpaMedication();
    assertFalse(epaMedication.isVaccine());
  }

  @Test
  void isVaccineShouldFindFalse() {
    val med = new EpaMedication();
    med.getExtension().add(EpaMedicationStructDef.VACCINE_EXT.asBooleanExtension(false));
    assertFalse(med.isVaccine());
  }

  @Test
  void isVaccineShouldFindTrue() {
    val med = new EpaMedication();
    med.getExtension().add(EpaMedicationStructDef.VACCINE_EXT.asBooleanExtension(true));
    assertTrue(med.isVaccine());
  }

  @Test
  void getTextFromCodingDisplay() {
    assertEquals(Optional.of("Manipulated from PZN..."), askMedication.getName());
  }

  @Test
  void getTextFromDisplayCodeText() {
    val med = new EpaMedication();
    med.getCode().setText("testCode");
    assertEquals(Optional.of("testCode"), med.getName());
  }

  @Test
  void getTextFromIngredientText() {
    val med = new EpaMedication();
    med.getIngredient()
        .add(
            new Medication.MedicationIngredientComponent()
                .setItem(new CodeableConcept().setText("testCode")));
    assertEquals(Optional.of("testCode"), med.getName());
  }

  @Test
  void getIngredientAtcListShouldWork() {
    val med = new EpaMedication();
    med.getIngredient()
        .add(
            new Medication.MedicationIngredientComponent()
                .setItem(
                    new CodeableConcept().addCoding(ATC.from("123", "AtcCodeDisplay").asCoding())));
    assertFalse(med.getIngredientAtcList().isEmpty());
  }

  @Test
  void getIngredientAtcListShouldWork2() {
    val med = new EpaMedication();
    med.getIngredient()
        .add(
            new Medication.MedicationIngredientComponent()
                .setItem(
                    new CodeableConcept().addCoding(ATC.from("123", "AtcCodeDisplay").asCoding())));
    assertEquals("123", med.getIngredientAtcList().get(0).getValue());
  }

  @Test
  void getIngredientAtcListShouldWorkWithEmptyList() {
    val med = new EpaMedication();
    med.getIngredient()
        .add(
            new Medication.MedicationIngredientComponent()
                .setItem(new CodeableConcept().addCoding(ASK.from("123").asCoding())));
    assertTrue(med.getIngredientAtcList().isEmpty());
  }

  @Test
  void shouldGetCodingsFromContainedMedication() {
    val med = buildGemErpKbpMedication();
    assertTrue(med.getContainedPharmaceuticalProducts().getFirst().getAtc().isPresent());
    val contMed = med.getContainedPharmaceuticalProducts();
    assertEquals(2, contMed.size());
    assertEquals("86751942", contMed.getFirst().getAtc().get().getValue());
    assertEquals("58764129", contMed.getLast().getAtc().get().getValue());
  }

  @Test
  void shouldGetNoContainedMedications() {
    val med = askMedication;
    val containedMedications = med.getContainedPharmaceuticalProducts();
    assertTrue(containedMedications.isEmpty());
  }

  private static EpaMedication buildGemErpKbpMedication() {
    val contained1 =
        buildContainedPharmaceuticalProduct("95443e05-0a7e-455b-8aea-1d9ce9ad88a2", "86751942");
    val contained2 =
        buildContainedPharmaceuticalProduct("fd9cce03-9873-4417-b676-9c396e6ad74b", "58764129");

    val med = new EpaMedication();
    med.setId("21e8f72c-b27e-488e-b004-0a4c04671ca0");
    med.getMeta()
        .addProfile("https://gematik.de/fhir/erp/StructureDefinition/GEM_ERP_PR_Medication|1.5");
    med.addContained(contained1);
    med.addContained(contained2);
    med.addExtension(EpaMedicationStructDef.VACCINE_EXT.asBooleanExtension(false));

    return med;
  }

  private static EpaMedication buildContainedPharmaceuticalProduct(String id, String atcCode) {
    val contained = new EpaMedication();
    contained.setId(id);
    contained.getMeta().addProfile(EpaMedicationStructDef.PHARMACEUTICAL_PROD.getCanonicalUrl());
    contained
        .getCode()
        .addCoding()
        .setSystem(DeBasisProfilCodeSystem.ATC.getCanonicalUrl())
        .setVersion("2026")
        .setCode(atcCode);
    return contained;
  }
}
