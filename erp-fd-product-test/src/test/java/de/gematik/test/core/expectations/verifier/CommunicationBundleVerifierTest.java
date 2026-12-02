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

package de.gematik.test.core.expectations.verifier;

import static de.gematik.test.core.expectations.verifier.CommunicationBundleVerifier.*;
import static org.junit.jupiter.api.Assertions.*;

import de.gematik.bbriccs.fhir.de.value.KVNR;
import de.gematik.bbriccs.fhir.de.value.TelematikID;
import de.gematik.bbriccs.utils.PrivateConstructorsUtil;
import de.gematik.test.core.expectations.requirements.CoverageReporter;
import de.gematik.test.core.expectations.requirements.ErpAfos;
import de.gematik.test.erezept.fhir.builder.erp.ErxCommunicationBuilder;
import de.gematik.test.erezept.fhir.r4.erp.ErxCommunication;
import de.gematik.test.erezept.fhir.r4.erp.ErxCommunicationBundle;
import de.gematik.test.erezept.fhir.testutil.ErpFhirParsingTest;
import de.gematik.test.erezept.fhir.values.AccessCode;
import de.gematik.test.erezept.fhir.values.PrescriptionId;
import de.gematik.test.erezept.fhir.values.TaskId;
import de.gematik.test.erezept.fhir.values.json.CommunicationDisReqMessage;
import de.gematik.test.erezept.fhir.values.json.CommunicationReplyMessage;
import de.gematik.test.erezept.fhir.valuesets.PrescriptionFlowType;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import javax.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import org.hl7.fhir.r4.model.Bundle;
import org.hl7.fhir.r4.model.Identifier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Slf4j
class CommunicationBundleVerifierTest extends ErpFhirParsingTest {

  private static final String PHARMACY_TID = "3-SMC-B-Testkarte--883110000163973";
  private static final String PATIENT_KVNR = "X110670787";
  private static final String KNOWN_COM_ID = "01ebda7b-83e2-9fc0-471f-12c70443747c";

  private static final String MESSAGE_READY_FOR_PICKUP = "Ihr Rezept ist abholbereit";
  private static final String MESSAGE_IN_DELIVERY = "Ihre Bestellung ist auf dem Weg";
  private static final String MESSAGE_NOT_AVAILABLE = "Das Medikament ist leider nicht lieferbar";
  private static final String MESSAGE_UNKNOWN = "Dieser Text ist in keiner Communication enthalten";

  private final LocalDate marchThe18thIn25 = LocalDate.of(2025, Month.MARCH, 18);

  /** 5 DispReqs from KVNR X110670787 to the pharmacy, one with the known id, sent in 2025 */
  private final ErxCommunicationBundle dispRequest =
      bundleOf(
          dispReq(KNOWN_COM_ID, marchThe18thIn25, marchThe18thIn25),
          dispReq("01ebda7b-8415-2558-2f78-8862845071b3", marchThe18thIn25, marchThe18thIn25),
          dispReq("01ebda7b-8416-bf80-9b91-8a1e4d1010d0", marchThe18thIn25, marchThe18thIn25),
          dispReq("01ebda7b-8418-4df0-1e16-f620b8931dab", marchThe18thIn25, marchThe18thIn25),
          dispReq("01ebda5c-34c7-8b18-7f4b-dde485a9210c", marchThe18thIn25, null));

  /** replies from the pharmacy (TelematikID as sender), sorted ascending by sent date */
  private final ErxCommunicationBundle replyBundle =
      bundleOf(
          reply("01ebda56-7e42-54b8-f5d6-56a331c535a3", LocalDate.of(2025, Month.MARCH, 16)),
          reply("01ebda5c-34c7-8b18-7f4b-dde485a9210c", LocalDate.of(2025, Month.MARCH, 17)),
          reply("01ebda7b-8415-2558-2f78-8862845071b3", marchThe18thIn25),
          reply("01ebda7b-8416-bf80-9b91-8a1e4d1010d0", marchThe18thIn25));

  /** single DispReq sent and received on 2025-03-18 */
  private final ErxCommunicationBundle shortValidComBundle =
      bundleOf(dispReq(KNOWN_COM_ID, marchThe18thIn25, marchThe18thIn25));

  /** replies (V3 payload) from the pharmacy with well-known message texts */
  private final ErxCommunicationBundle messageBundle =
      bundleOf(
          replyWithText(MESSAGE_READY_FOR_PICKUP),
          replyWithText(MESSAGE_IN_DELIVERY),
          replyWithText(MESSAGE_NOT_AVAILABLE));

  private static ErxCommunicationBundle bundleOf(ErxCommunication... communications) {
    val bundle = new ErxCommunicationBundle();
    bundle.setType(Bundle.BundleType.SEARCHSET);
    bundle.setTotal(communications.length);
    Arrays.stream(communications)
        .forEach(
            com ->
                bundle
                    .addEntry()
                    .setFullUrl("Communication/" + com.getIdPart())
                    .setResource(com)
                    .getSearch()
                    .setMode(Bundle.SearchEntryMode.MATCH));
    return bundle;
  }

  private static ErxCommunication dispReq(String id, LocalDate sent, @Nullable LocalDate received) {
    val com =
        ErxCommunicationBuilder.forDispenseRequest(CommunicationDisReqMessage.forV1().build())
            .basedOn(TaskId.from(PrescriptionId.random()), AccessCode.random())
            .receiver(PHARMACY_TID)
            .sender(PATIENT_KVNR)
            .flowType(PrescriptionFlowType.FLOW_TYPE_160)
            .build();
    com.setId(id);
    com.setSent(toDate(sent));
    Optional.ofNullable(received)
        .map(CommunicationBundleVerifierTest::toDate)
        .ifPresent(com::setReceived);
    return com;
  }

  private static ErxCommunication reply(String id, LocalDate sent) {
    return reply(id, sent, CommunicationReplyMessage.forV1().build());
  }

  private static ErxCommunication reply(
      String id, LocalDate sent, CommunicationReplyMessage message) {
    val com =
        ErxCommunicationBuilder.asReply(message)
            .basedOn(TaskId.from(PrescriptionId.random()))
            .receiver(PATIENT_KVNR)
            .sender(PHARMACY_TID)
            .build();
    com.setId(id);
    com.setSent(toDate(sent));
    com.setReceived(toDate(sent));
    return com;
  }

  private ErxCommunication replyWithText(String text) {
    return reply(
        UUID.randomUUID().toString(),
        marchThe18thIn25,
        CommunicationReplyMessage.forV3().text(text).build());
  }

  private static Date toDate(LocalDate date) {
    return Date.from(date.atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant());
  }

  @BeforeEach
  void init() {
    CoverageReporter.getInstance().startTestcase("not needed");
  }

  @Test
  void shouldNotInstantiateUtilityClass() {
    assertTrue(PrivateConstructorsUtil.isUtilityConstructor(CommunicationBundleVerifier.class));
  }

  @Test
  void shouldFindId() {
    val step =
        CommunicationBundleVerifier.containsCommunicationWithId(KNOWN_COM_ID, ErpAfos.A_19520);
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileMissingId() {
    val step =
        CommunicationBundleVerifier.containsCommunicationWithId(
            "01ebbe1d-b718-ec48-f02d-73a051be0000", ErpAfos.A_19520);
    assertThrows(AssertionError.class, () -> step.apply(dispRequest));
  }

  @ParameterizedTest
  @ValueSource(strings = {MESSAGE_READY_FOR_PICKUP, MESSAGE_IN_DELIVERY, MESSAGE_NOT_AVAILABLE})
  void shouldFindCommunicationMessage(String message) {
    val step = containsCommunicationMessage(message);
    assertDoesNotThrow(() -> step.apply(messageBundle));
  }

  @Test
  void shouldFindPartialCommunicationMessage() {
    val step = containsCommunicationMessage("abholbereit");
    assertDoesNotThrow(() -> step.apply(messageBundle));
  }

  @Test
  void shouldFindCommunicationMessageInSingleEntryBundle() {
    val singleBundle = bundleOf(replyWithText(MESSAGE_IN_DELIVERY));
    val step = containsCommunicationMessage(MESSAGE_IN_DELIVERY);
    assertDoesNotThrow(() -> step.apply(singleBundle));
  }

  @Test
  void shouldThrowWhileMissingCommunicationMessage() {
    val step = containsCommunicationMessage(MESSAGE_UNKNOWN);
    assertThrows(AssertionError.class, () -> step.apply(messageBundle));
  }

  @Test
  void shouldThrowWhileCommunicationMessageDiffersInCase() {
    val step = containsCommunicationMessage(MESSAGE_READY_FOR_PICKUP.toUpperCase());
    assertThrows(AssertionError.class, () -> step.apply(messageBundle));
  }

  @Test
  void shouldThrowWhileSearchingMessageInEmptyBundle() {
    val step = containsCommunicationMessage(MESSAGE_READY_FOR_PICKUP);
    var bundle = bundleOf();
    assertThrows(AssertionError.class, () -> step.apply(bundle));
  }

  @Test
  void shouldFindNoId() {
    val step =
        CommunicationBundleVerifier.containsNoCommunicationWithId(
            "01ebbe1d-b718-ec48-f02d-73a051b0000", ErpAfos.A_19520);
    step.apply(dispRequest);
  }

  @Test
  void shouldThrowWhileMissingNoId() {
    val step =
        CommunicationBundleVerifier.containsNoCommunicationWithId(
            "01ebda7b-83e2-9fc0-471f-12c70443747c", ErpAfos.A_19520);
    assertThrows(AssertionError.class, () -> step.apply(dispRequest));
  }

  @Test
  void shouldCountCorrect() {
    val step = CommunicationBundleVerifier.containsCountOfCommunication(5, ErpAfos.A_19521);
    step.apply(dispRequest);
  }

  @Test
  void shoulThrowWhileCounting() {
    val step = CommunicationBundleVerifier.containsCountOfCommunication(4, ErpAfos.A_19521);
    assertThrows(AssertionError.class, () -> step.apply(dispRequest));
  }

  @Test
  void shouldCompareRecipientCorrect() {
    val step =
        CommunicationBundleVerifier.containsOnlyRecipientWith(
            "3-SMC-B-Testkarte--883110000163973", ErpAfos.A_19521);
    step.apply(dispRequest);
  }

  @Test
  void shoulThrowWhileCompareRecipient() {
    val step = CommunicationBundleVerifier.containsOnlyRecipientWith("X110499478", ErpAfos.A_19521);
    assertThrows(AssertionError.class, () -> step.apply(dispRequest));
  }

  @Test
  void shouldCompareSenderAsKvnrCorrect() {
    val step = CommunicationBundleVerifier.onlySenderWith(KVNR.from("X110670787"));
    step.apply(dispRequest);
  }

  @Test
  void shouldCompareSenderAsTelematikIdCorrect() {
    val step =
        CommunicationBundleVerifier.onlySenderWith(
            TelematikID.from("3-SMC-B-Testkarte--883110000163973"));
    step.apply(replyBundle);
  }

  @Test
  void shouldCompareSenderCorrect() {
    val step = CommunicationBundleVerifier.onlySenderWith("X110670787", ErpAfos.A_19521);
    step.apply(dispRequest);
  }

  @Test
  void shouldThrowWhileCompareSender() {
    val step =
        CommunicationBundleVerifier.onlySenderWith("5-2-KH-APO-Waldesrand-01", ErpAfos.A_19521);
    assertThrows(AssertionError.class, () -> step.apply(dispRequest));
  }

  @Test
  void shouldVerifySenDateIsEqual() {
    val testDate = LocalDate.of(2025, Month.MARCH, 18);
    val step = sentDateIsEqual(testDate);
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldVerifySendDateIsNotEqualWithPredicateCorrect() {
    val testDate = LocalDate.of(2024, Month.JULY, 30);
    val step =
        verifySentDateWithPredicate(
            ld -> !ld.isEqual(testDate), "auch .." + testDate + " braucht nen Verifier...");
    assertDoesNotThrow(() -> step.apply(dispRequest));
  }

  @Test
  void shouldVerifySendDateEqualsWithPredicateCorrect() {

    val step =
        verifySentDateWithPredicate(
            ld -> ld.isEqual(marchThe18thIn25),
            "auch .." + marchThe18thIn25 + " braucht nen Verifier...");
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldVerifySendDateBeforeWithPredicateCorrect() {
    val testDate = LocalDate.of(2026, Month.MARCH, 24);
    val step =
        verifySentDateWithPredicate(
            ld -> ld.isBefore(testDate), "auch .." + testDate + " braucht nen Verifier...");
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldVerifySendDateIsAfterWithPredicateCorrect() {
    val step =
        verifySentDateWithPredicate(
            ld -> ld.isAfter(marchThe18thIn25.minusDays(1)),
            "auch .." + marchThe18thIn25.minusDays(1) + " braucht nen Verifier...");
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifyEqualsSendDateWithPredicate() {
    val testDate = LocalDate.of(2024, Month.MARCH, 24);
    val step =
        verifySentDateWithPredicate(
            ld -> ld.isEqual(testDate), "auch .." + testDate + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifyEqualsSendDateWithPredicate2() {
    val testDate = LocalDate.of(2024, Month.MARCH, 21);
    val step =
        verifySentDateWithPredicate(
            ld -> ld.isEqual(testDate), "auch .." + testDate + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifySendDateBeforeWithPredicate() {
    val testDate = LocalDate.of(2024, Month.MARCH, 22);
    val step =
        verifySentDateWithPredicate(
            ld -> ld.isBefore(testDate), "auch .." + testDate + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifySendDateBeforeWithPredicate2() {
    val testDate = LocalDate.of(2025, Month.MARCH, 18);
    val step =
        verifySentDateWithPredicate(
            ld -> ld.isBefore(testDate), "auch .." + testDate + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @ParameterizedTest
  @ValueSource(ints = {0, 1, 5, 10})
  void shouldThrowWhileVerifySendDateIsAfterWithPredicate(int plusDays) {

    val step =
        verifySentDateWithPredicate(
            ld -> ld.isAfter(marchThe18thIn25.plusDays(plusDays)),
            "auch .." + marchThe18thIn25 + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldVerifyReceivedDateEqualsWithPredicateCorrect() {
    val step =
        verifyReceivedDateWithPredicate(
            ld -> ld.isEqual(marchThe18thIn25),
            "auch .." + marchThe18thIn25 + " braucht nen Verifier...");
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldVerifyReceivedDateEqualsCorrect() {
    val step = receivedDateIsEqualTo(marchThe18thIn25);
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifyReceivedDateEqualsWithPredicate1() {
    val testDate = LocalDate.of(2024, Month.MARCH, 21);
    val step =
        verifyReceivedDateWithPredicate(
            ld -> ld.isEqual(testDate), "auch .." + testDate + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifyReceivedDateEqualsWithPredicate2() {
    val testDate = LocalDate.of(2024, Month.MARCH, 23);
    val step =
        verifyReceivedDateWithPredicate(
            ld -> ld.isEqual(testDate), "auch .." + testDate + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldVerifyReceivedDateBeforeWithPredicateCorrect() {
    val testDate = LocalDate.of(2026, Month.MARCH, 23);
    val step =
        verifyReceivedDateWithPredicate(
            ld -> ld.isBefore(testDate), "auch .." + testDate + " braucht nen Verifier...");
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifyReceivedDateBeforeWithPredicate1() {
    val step =
        verifyReceivedDateWithPredicate(
            ld -> ld.isBefore(marchThe18thIn25.minusDays(2)),
            "auch .." + marchThe18thIn25.minusDays(2) + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifyReceivedDateBeforeWithPredicate2() {
    val testDate = LocalDate.of(2025, Month.MARCH, 18);
    val step =
        verifyReceivedDateWithPredicate(
            ld -> ld.isBefore(testDate), "auch .." + testDate + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldVerifyReceivedDatAfterWithPredicateCorrect() {
    val step =
        verifyReceivedDateWithPredicate(
            ld -> ld.isAfter(marchThe18thIn25.minusDays(4)),
            "auch .." + marchThe18thIn25 + " braucht nen Verifier...");
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifyReceivedDatAfterWithPredicate1() {
    val step =
        verifyReceivedDateWithPredicate(
            ld -> ld.isAfter(marchThe18thIn25),
            "auch .." + marchThe18thIn25 + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifyReceivedDateAfterWithPredicate2() {
    val step =
        verifyReceivedDateWithPredicate(
            ld -> ld.isAfter(marchThe18thIn25.plusDays(1)),
            "auch .." + marchThe18thIn25 + " braucht nen Verifier...");
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldVerifySendDateAscendSortedBundle() {
    val step = verifySentDateIsSortedAscend();
    assertDoesNotThrow(() -> step.apply(replyBundle));
  }

  @Test
  void shouldVerifySendDateAscendSortedBundle2() {
    val prescriptionId = "160.000.006.993.636.55";
    val com = dispReq("01ebe222-4405-2b58-6834-434ee850fca6", marchThe18thIn25, null);
    com.addIdentifier(
        new Identifier()
            .setSystem("https://gematik.de/fhir/erp/NamingSystem/GEM_ERP_NS_PrescriptionId")
            .setValue(prescriptionId));
    val bundleWithIdentifier = bundleOf(com);
    val step = containsOnlyIdentifierWith(prescriptionId);
    assertDoesNotThrow(() -> step.apply(bundleWithIdentifier));
  }

  @Test
  void shouldVerifySentDateIsAfterCorrect() {
    val testDate = LocalDate.of(1, Month.MARCH, 21);
    val step = verifySentDateIsAfter(testDate);
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldVerifySentDateIsBeforeCorrect() {
    val testDate = LocalDate.of(2025, Month.MARCH, 23);
    val step = verifySentDateIsBefore(testDate);
    assertDoesNotThrow(() -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifySentDateIsBefore() {
    val testDate = LocalDate.of(2024, Month.MARCH, 21);
    val step = verifySentDateIsBefore(testDate);
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifySentDateIsAfter() {
    val testDate = LocalDate.of(2025, Month.MARCH, 23);
    val step = verifySentDateIsAfter(testDate);
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }

  @Test
  void shouldThrowWhileVerifySentDateIsAfter2() {

    val step = verifySentDateIsAfter(marchThe18thIn25.plusDays(5));
    assertThrows(AssertionError.class, () -> step.apply(shortValidComBundle));
  }
}
