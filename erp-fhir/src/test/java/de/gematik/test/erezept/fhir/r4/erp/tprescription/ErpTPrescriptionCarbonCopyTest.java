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

package de.gematik.test.erezept.fhir.r4.erp.tprescription;

import static de.gematik.test.erezept.fhir.valuesets.eu.EuPartNaming.DISPENSEINFORMATION;
import static org.junit.jupiter.api.Assertions.*;

import de.gematik.bbriccs.fhir.coding.exceptions.MissingFieldException;
import de.gematik.test.erezept.eml.fhir.builder.componentbuilder.dgmp.DosageDgMPBuilder;
import de.gematik.test.erezept.eml.fhir.builder.componentbuilder.dgmp.UnitsOfTimeDE;
import de.gematik.test.erezept.eml.fhir.valuesets.BmpDosiereinheit;
import de.gematik.test.erezept.fhir.profiles.definitions.GemErpTPrescStructDef;
import de.gematik.test.erezept.fhir.profiles.systems.ErpWorkflowNamingSystem;
import de.gematik.test.erezept.fhir.profiles.version.TPrescrVersion;
import de.gematik.test.erezept.fhir.testutil.ErpFhirParsingTest;
import de.gematik.test.erezept.fhir.valuesets.Darreichungsform;
import java.util.List;
import lombok.val;
import org.hl7.fhir.r4.model.InstantType;
import org.hl7.fhir.r4.model.Parameters;
import org.hl7.fhir.r4.model.Timing;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class ErpTPrescriptionCarbonCopyTest extends ErpFhirParsingTest {

  private static ErpTPrescriptionCarbonCopy erpTPrescriptionCarbonCopy;

  @BeforeAll
  static void setUp() {
    erpTPrescriptionCarbonCopy = new ErpTPrescriptionCarbonCopy();
    erpTPrescriptionCarbonCopy
        .getMeta()
        .addProfile(GemErpTPrescStructDef.CARBON_COPY.getVersionedUrl(TPrescrVersion.V1_2));
    erpTPrescriptionCarbonCopy.addParameter("rxPrescription", 0);
    erpTPrescriptionCarbonCopy.addParameter("rxDispensation", 1);
    erpTPrescriptionCarbonCopy
        .getParameter("rxPrescription")
        .setPart(
            List.of(
                new Parameters.ParametersParameterComponent()
                    .setName("medication")
                    .setResource(
                        new ErpTPrescriptionMedication()
                            .setForm(Darreichungsform.HKP.asCodeableConcept())),
                new Parameters.ParametersParameterComponent()
                    .setName("prescriptionId")
                    .setValue(ErpWorkflowNamingSystem.PRESCRIPTION_ID.asIdentifier("123"))));
    val dosage =
        DosageDgMPBuilder.dosageWhenEntry(
            2,
            BmpDosiereinheit.MIO_E,
            List.of(Timing.EventTiming.MORN, Timing.EventTiming.EVE),
            12.5,
            UnitsOfTimeDE.JAHR,
            2,
            Timing.UnitsOfTime.WK,
            List.of(Timing.DayOfWeek.TUE, Timing.DayOfWeek.THU));

    erpTPrescriptionCarbonCopy
        .getParameter("rxDispensation")
        .setPart(
            List.of(
                new Parameters.ParametersParameterComponent()
                    .setName(DISPENSEINFORMATION.getCode())
                    .setPart(
                        List.of(
                            new Parameters.ParametersParameterComponent()
                                .setName("medication")
                                .setResource(
                                    new ErpTPrescriptionMedication()
                                        .setForm(Darreichungsform.PUE.asCodeableConcept())),
                            new Parameters.ParametersParameterComponent()
                                .setName("medicationDispense")
                                .setResource(
                                    new ErpCarbonCopyMediDispense()
                                        .addDosageInstruction(dosage))))));
  }

  @Test
  void shouldGetDosageFromDispensation() {
    assertNotNull(erpTPrescriptionCarbonCopy.getMedicationDispense().getDosageInstruction());
    assertEquals(
        1, erpTPrescriptionCarbonCopy.getMedicationDispense().getDosageInstruction().size());
  }

  @Test
  void getDescription() {
    assertNotNull(erpTPrescriptionCarbonCopy.getDescription());
  }

  @Test
  void getMedicationFromPrescription() {
    assertNotNull(erpTPrescriptionCarbonCopy.getMedicationFromPrescription());
  }

  @Test
  void getMedicationFromDispensation() {
    assertNotNull(erpTPrescriptionCarbonCopy.getMedicationFromDispensation());
  }

  @Test
  void shouldGetCorrectPrescriptionId() {
    assertNotNull(erpTPrescriptionCarbonCopy.getPrescriptionId());
    assertEquals("123", erpTPrescriptionCarbonCopy.getPrescriptionId().getValue());
  }

  @Test
  void shouldGetDarreichungsFormFromPrescription() {
    assertEquals(
        Darreichungsform.HKP,
        erpTPrescriptionCarbonCopy.getMedicationFromPrescription().getDarreichungsform());
  }

  @Test
  void shouldGetDarreichungsFormFromDipensation() {
    assertEquals(
        Darreichungsform.PUE,
        erpTPrescriptionCarbonCopy.getMedicationFromDispensation().getDarreichungsform());
  }

  @Test
  void shouldGetDarreichungsFormFromPrescription2() {
    assertNotEquals(
        Darreichungsform.KPG,
        erpTPrescriptionCarbonCopy.getMedicationFromPrescription().getDarreichungsform());
  }

  @Test
  void shouldGetDarreichungsFormFromDipensation2() {
    assertNotEquals(
        Darreichungsform.KPG,
        erpTPrescriptionCarbonCopy.getMedicationFromDispensation().getDarreichungsform());
  }

  @Test
  void shouldFindNoSignatureDate() {
    assertThrows(
        MissingFieldException.class,
        () -> erpTPrescriptionCarbonCopy.getPrescriptionSignatureDate());
  }

  @Test
  void shouldFindSignatureDate() {
    val cc = new ErpTPrescriptionCarbonCopy();
    cc.addParameter("rxPrescription", 0);

    cc.getParameterFirstRep()
        .setPart(
            List.of(
                new Parameters.ParametersParameterComponent()
                    .setName("prescriptionSignatureDate")
                    .setValue(new InstantType("2026-10-02T09:48:13.000+00:00"))));
    assertNotNull(cc.getPrescriptionSignatureDate());
    assertEquals("2026-10-02T09:48:13.000Z", cc.getPrescriptionSignatureDate());
  }
}
