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

package de.gematik.test.erezept.integration.communication;

import static de.gematik.test.core.expectations.verifier.CommunicationBundleVerifier.*;
import static de.gematik.test.core.expectations.verifier.CommunicationVerifier.emptyReceivedElement;
import static de.gematik.test.core.expectations.verifier.CommunicationVerifier.presentReceivedElement;
import static de.gematik.test.core.expectations.verifier.ErpResponseVerifier.returnCode;
import static de.gematik.test.core.expectations.verifier.ErpResponseVerifier.returnCodeIsBetween;
import static de.gematik.test.core.expectations.verifier.OperationOutcomeVerifier.operationOutcomeContainsInDetailText;
import static de.gematik.test.erezept.actions.ErpInteractionPoller.getStpPollingByCommunicationMessage;
import static java.text.MessageFormat.format;

import de.gematik.bbriccs.fhir.de.valueset.InsuranceTypeDe;
import de.gematik.test.core.ArgumentComposer;
import de.gematik.test.core.annotations.Actor;
import de.gematik.test.core.annotations.TestcaseId;
import de.gematik.test.core.expectations.requirements.ErpAfos;
import de.gematik.test.core.expectations.verifier.CommunicationBundleVerifier;
import de.gematik.test.core.expectations.verifier.CommunicationVerifier;
import de.gematik.test.erezept.ErpTest;
import de.gematik.test.erezept.actions.*;
import de.gematik.test.erezept.actions.communication.GetMessage;
import de.gematik.test.erezept.actions.communication.GetMessages;
import de.gematik.test.erezept.actions.communication.SendMessages;
import de.gematik.test.erezept.actors.DoctorActor;
import de.gematik.test.erezept.actors.ErpActor;
import de.gematik.test.erezept.actors.PatientActor;
import de.gematik.test.erezept.actors.PharmacyActor;
import de.gematik.test.erezept.client.rest.param.SortOrder;
import de.gematik.test.erezept.client.usecases.CommunicationGetByIdCommand;
import de.gematik.test.erezept.client.usecases.search.CommunicationSearch;
import de.gematik.test.erezept.fhir.extensions.erp.SupplyOptionsType;
import de.gematik.test.erezept.fhir.r4.erp.ErxTask;
import de.gematik.test.erezept.fhir.values.json.CommunicationDisReqMessage;
import de.gematik.test.erezept.fhir.values.json.CommunicationReplyMessage;
import de.gematik.test.erezept.screenplay.util.PrescriptionAssignmentKind;
import de.gematik.test.erezept.tasks.Reporter;
import de.gematik.test.erezept.tasks.WaitAMoment;
import de.gematik.test.erezept.toggle.CommunicationWaitToggle;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import lombok.val;
import net.serenitybdd.annotations.WithTag;
import net.serenitybdd.junit5.SerenityJUnit5Extension;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(SerenityJUnit5Extension.class)
@DisplayName("Communication Get Tests")
@Tag("Communication")
class GetMessagesIT extends ErpTest {

  private static final Integer WAITING_TIME = featureConf.getToggle(new CommunicationWaitToggle());

  @Actor(name = "Sina Hüllmann")
  private PatientActor sina;

  @Actor(name = "Hanna Bäcker")
  private PatientActor hanna;

  @Actor() private PatientActor randomPatient;

  @Actor(name = "Dr. Schraßer")
  private DoctorActor doc;

  @Actor(name = "Am Flughafen")
  private PharmacyActor airportApo;

  @Actor(name = "Am Waldesrand")
  private PharmacyActor woodlandPharma;

  private static Stream<Arguments> getCommunicationTestComposer() {
    return ArgumentComposer.composeWith()
        .arguments()
        .multiply(0, PrescriptionAssignmentKind.class)
        .multiply(1, SupplyOptionsType.class)
        .multiply(2, List.of(InsuranceTypeDe.GKV, InsuranceTypeDe.PKV))
        .create();
  }

  @TestcaseId("ERP_COMMUNICATION_GET_01")
  @ParameterizedTest(
      name =
          "[{index}] -> Ein Apotheke versucht mittels Id eine Nachricht von einem {2}-Versicherten"
              + " als {0} und SupplyOption {1} abzurufen, die nicht für sie ist!")
  @DisplayName("Es muss geprüft werden, dass nur der Adressierte seine Nachricht abrufen kann")
  @MethodSource("getCommunicationTestComposer")
  void shouldNotGetForeignCommunicationsAsPharmacy(
      PrescriptionAssignmentKind assignmentKind,
      SupplyOptionsType supplyOptionsType,
      InsuranceTypeDe insuranceType) {
    hanna.changePatientInsuranceType(InsuranceTypeDe.PKV);
    val task = prescribe(assignmentKind, hanna);
    val dispRequest =
        hanna.performs(
            SendMessages.to(woodlandPharma)
                .forTask(task)
                .asDispenseRequest(
                    CommunicationDisReqMessage.forV1()
                        .supplyOptionsType(supplyOptionsType)
                        .hint(
                            "Nachricht zum testen des ErpFD bezüglich Communication: Ist das"
                                + " Medikament No.1 heute noch verfügbar, liebe Apo"
                                + " woodlandPharma?")
                        .build()));
    val airportRequest =
        airportApo.performs(
            GetMessage.byId(
                new CommunicationGetByIdCommand(dispRequest.getExpectedResponse().getIdPart())));
    airportApo.attemptsTo(
        Verify.that(airportRequest)
            .withOperationOutcome()
            .hasResponseWith(returnCode(404))
            .and(
                operationOutcomeContainsInDetailText(
                    "no Communication found for id", ErpAfos.A_19520))
            .isCorrect());

    woodlandPharma.attemptsTo(
        WaitAMoment.until(WAITING_TIME, TimeUnit.MILLISECONDS)
            .becauseOf(
                "for the moment we need to wait a bit until the messages are ready to become"
                    + " available"));

    val woodlandCommunications =
        woodlandPharma.performs(
            GetMessages.fromServerWith(
                CommunicationSearch.getAllCommunications(SortOrder.DESCENDING)));
    woodlandPharma.attemptsTo(
        Verify.that(woodlandCommunications)
            .withExpectedType()
            .and(
                CommunicationBundleVerifier.containsCommunicationWithId(
                    dispRequest.getExpectedResponse().getIdPart(), ErpAfos.A_19520))
            .isCorrect());
  }

  @TestcaseId("ERP_COMMUNICATION_GET_02")
  @ParameterizedTest(
      name =
          "[{index}] -> Ein Apotheke versucht ihre neuen Nachrichten für einen {2}-Versicherten als"
              + " {0} und Belieferungsoption {1} abzurufen!")
  @DisplayName("Es muss geprüft werden, dass eine Apotheke nur neue Nachrichten abrufen kann")
  @MethodSource("getCommunicationTestComposer")
  void shouldGetCorrectCountOfNewCommunicationsAsPharmacy(
      PrescriptionAssignmentKind assignmentKind,
      SupplyOptionsType supplyOptionsType,
      InsuranceTypeDe insuranceType) {
    hanna.changePatientInsuranceType(insuranceType);
    val getNewCommunicationFirst =
        woodlandPharma.performs(
            GetMessages.fromServerWith(CommunicationSearch.getNewCommunications()));
    val countOfNewMessages =
        getNewCommunicationFirst.getExpectedResponse().getCommunications().size();
    woodlandPharma.attemptsTo(
        Verify.that(getNewCommunicationFirst)
            .withExpectedType()
            .and(
                CommunicationBundleVerifier.containsCountOfCommunication(
                    countOfNewMessages, ErpAfos.A_19521))
            .isCorrect());
    val task = prescribe(assignmentKind, hanna);
    val counterToSendMessages = 5;
    val expectation = Math.min(50, countOfNewMessages + counterToSendMessages);
    sendMultipleDispenseRequestsAndCount(
        hanna, woodlandPharma, task, supplyOptionsType, counterToSendMessages);
    woodlandPharma.attemptsTo(
        WaitAMoment.until(WAITING_TIME, TimeUnit.MILLISECONDS)
            .becauseOf(
                "for the moment we need to wait a bit until the messages are ready to become"
                    + " available"));
    val getNewCommunicationSecond =
        woodlandPharma.performs(
            GetMessages.fromServerWith(CommunicationSearch.getNewCommunications()));
    woodlandPharma.attemptsTo(
        Verify.that(getNewCommunicationSecond)
            .withExpectedType()
            .and(
                CommunicationBundleVerifier.containsCountOfCommunication(
                    expectation, ErpAfos.A_19521))
            .isCorrect());
  }

  @TestcaseId("ERP_COMMUNICATION_GET_03")
  @ParameterizedTest(
      name =
          "[{index}] ->  Ein Patient versucht als {2}-Versicherter mittels Id eine Nachricht als"
              + " {0} und SupplyOption {1} abzurufen, die nicht für ihn ist!")
  @DisplayName(
      "Es muss geprüft werden, dass eine Patient nur seine eigenen Nachrichten abrufen kann")
  @MethodSource("getCommunicationTestComposer")
  void shouldNotGetForeignCommunicationsAsPatient(
      PrescriptionAssignmentKind assignmentKind,
      SupplyOptionsType supplyOptionsType,
      InsuranceTypeDe insuranceType) {

    sina.changePatientInsuranceType(insuranceType);
    val task = prescribe(assignmentKind, sina);

    val replyMessage =
        CommunicationReplyMessage.forV1()
            .supplyOptionsType(supplyOptionsType)
            .infoText("don´t worry, your medicine is ready for take of ;-)")
            .build();

    val reqMessageResponse =
        woodlandPharma.performs(
            SendMessages.to(hanna).forTask(task).asReply(replyMessage, woodlandPharma));

    woodlandPharma.attemptsTo(
        Verify.that(reqMessageResponse).withExpectedType().has(emptyReceivedElement()).isCorrect());
    woodlandPharma.attemptsTo(
        WaitAMoment.until(WAITING_TIME, TimeUnit.MILLISECONDS)
            .becauseOf(
                "for the moment we need to wait a bit until the messages are ready to become"
                    + " available"));
    val getReqMessageResponse =
        hanna.performs(GetMessage.byId(reqMessageResponse.getExpectedResponse()));

    hanna.attemptsTo(
        Verify.that(getReqMessageResponse)
            .withExpectedType()
            .and(
                CommunicationVerifier.matchId(
                    reqMessageResponse.getExpectedResponse().getIdPart(), ErpAfos.A_19520))
            .isCorrect());

    val getReqMessageResponseAsSina =
        sina.performs(GetMessage.byId(reqMessageResponse.getExpectedResponse()));

    sina.attemptsTo(
        Verify.that(getReqMessageResponseAsSina)
            .withOperationOutcome()
            .hasResponseWith(returnCodeIsBetween(400, 410))
            .and(
                operationOutcomeContainsInDetailText(
                    "no Communication found for id", ErpAfos.A_19520))
            .isCorrect());
  }

  @TestcaseId("ERP_COMMUNICATION_GET_04")
  @ParameterizedTest(
      name =
          "[{index}] -> Ein {2}-Patient versucht seine neuen Nachrichten für {0} und"
              + " Belieferungsoption {1} abzurufen!")
  @DisplayName("Es muss geprüft werden, dass ein Patient nur neue Nachrichten abrufen kann")
  @MethodSource("getCommunicationTestComposer")
  void shouldGetCorrectCountOfNewCommunicationsAsPatient(
      PrescriptionAssignmentKind assignmentKind,
      SupplyOptionsType supplyOptionsType,
      InsuranceTypeDe insuranceType)
      throws InterruptedException {
    randomPatient.changePatientInsuranceType(insuranceType);
    val task = prescribe(assignmentKind, randomPatient);
    val communicationCount =
        randomPatient
            .performs(GetMessages.fromServerWith(CommunicationSearch.getNewCommunications()))
            .getExpectedResponse()
            .getCommunications()
            .size();
    int noOfSendMessages = 5;
    val expactation = communicationCount + noOfSendMessages;
    sendMultipleReplyAndCount(airportApo, randomPatient, task, supplyOptionsType, noOfSendMessages);

    randomPatient.attemptsTo(
        WaitAMoment.until(WAITING_TIME, TimeUnit.MILLISECONDS)
            .becauseOf(
                "for the moment we need to wait a bit until the messages are ready to become"
                    + " available"));

    val updatedMessages =
        randomPatient.performs(
            GetMessages.fromServerWith(CommunicationSearch.getNewCommunications()));

    randomPatient.attemptsTo(
        Verify.that(updatedMessages)
            .withExpectedType()
            .hasResponseWith(returnCode(200))
            .and(containsCountOfCommunication(expactation, ErpAfos.A_19520))
            .isCorrect());
  }

  @TestcaseId("ERP_COMMUNICATION_GET_05")
  @ParameterizedTest(
      name =
          "[{index}] -> Ein {2}-Patient und eine Apotheke versuchen Nachrichten als {0} und"
              + " Belieferungsoption {1} über Recipient sortiert abzurufen!")
  @DisplayName(
      "Es muss geprüft werden, dass eine Patient bzw. eine Apotheke Nachrichten von einem"
          + " bestimmten Empfänger abrufen können")
  @MethodSource("getCommunicationTestComposer")
  void shouldGetCorrectRecipientCommunications(
      PrescriptionAssignmentKind assignmentKind,
      SupplyOptionsType supplyOptionsType,
      InsuranceTypeDe insuranceType) {
    sina.changePatientInsuranceType(insuranceType);
    val task = prescribe(assignmentKind, sina);

    val reply =
        woodlandPharma.performs(
            SendMessages.to(sina)
                .forTask(task)
                .asReply(
                    CommunicationReplyMessage.forV1()
                        .supplyOptionsType(supplyOptionsType)
                        .infoText("how much is the fish?")
                        .build(),
                    woodlandPharma));
    woodlandPharma.attemptsTo(Verify.that(reply).isFromExpectedType());
    sina.performs(
        SendMessages.to(woodlandPharma)
            .forTask(task)
            .asDispenseRequest(
                CommunicationDisReqMessage.forV1()
                    .supplyOptionsType(supplyOptionsType)
                    .hint("how much is the fish, now?")
                    .build()));
    woodlandPharma.attemptsTo(
        WaitAMoment.until(WAITING_TIME, TimeUnit.MILLISECONDS)
            .becauseOf(
                "for the moment we need to wait a bit until the messages are ready to become"
                    + " available"));
    val messagesFromSinaForSina =
        sina.performs(
            GetMessages.fromServerWith(
                CommunicationSearch.getRecipientCommunications(sina.getKvnr().getValue())));
    sina.attemptsTo(
        Verify.that(messagesFromSinaForSina)
            .withExpectedType()
            .and(
                CommunicationBundleVerifier.containsOnlyRecipientWith(
                    sina.getKvnr().getValue(), ErpAfos.A_19522))
            .isCorrect());
    val sinaMessagesAtWoodland =
        woodlandPharma.performs(
            GetMessages.fromServerWith(
                CommunicationSearch.getRecipientCommunications(sina.getKvnr().getValue())));
    woodlandPharma.attemptsTo(
        Verify.that(sinaMessagesAtWoodland)
            .withExpectedType()
            .and(
                CommunicationBundleVerifier.containsOnlyRecipientWith(
                    sina.getKvnr().getValue(), ErpAfos.A_19522))
            .isCorrect());
  }

  @TestcaseId("ERP_COMMUNICATION_GET_06")
  @ParameterizedTest(
      name =
          "[{index}] -> Ein {2}-Patient und eine Apotheke versuchten Nachrichten für {0} und"
              + " Belieferungsoption {1} über Sender sortiert abzurufen!")
  @DisplayName(
      "Es muss geprüft werden, dass eine Patient, eine Apotheke Nachrichten von einem bestimmten"
          + " Sender abrufen können")
  @MethodSource("getCommunicationTestComposer")
  void shouldGetCorrectSenderCommunications(
      PrescriptionAssignmentKind assignmentKind,
      SupplyOptionsType supplyOptionsType,
      InsuranceTypeDe insuranceType) {
    sina.changePatientInsuranceType(insuranceType);

    val task = prescribe(assignmentKind, sina);
    sina.attemptsTo(
        Verify.that(
                sina.performs(
                    SendMessages.to(woodlandPharma)
                        .forTask(task)
                        .asDispenseRequest(
                            CommunicationDisReqMessage.forV1()
                                .supplyOptionsType(supplyOptionsType)
                                .hint("nope, we´ll get SMOK!")
                                .build())))
            .isFromExpectedType());
    woodlandPharma.attemptsTo(
        Verify.that(
                woodlandPharma.performs(
                    SendMessages.to(sina)
                        .forTask(task)
                        .asReply(
                            CommunicationReplyMessage.forV1()
                                .supplyOptionsType(supplyOptionsType)
                                .infoText("We can deliver a mask, too")
                                .build(),
                            woodlandPharma)))
            .isFromExpectedType());

    woodlandPharma.attemptsTo(
        WaitAMoment.until(WAITING_TIME, TimeUnit.MILLISECONDS)
            .becauseOf(
                "for the moment we need to wait a bit until the messages are ready to become"
                    + " available"));
    val woodMessagesFromSina =
        woodlandPharma.performs(
            GetMessages.fromServerWith(
                CommunicationSearch.getSenderCommunications(sina.getKvnr().getValue())));
    val sinaMessagesFromWoodland =
        sina.performs(
            GetMessages.fromServerWith(
                CommunicationSearch.getSenderCommunications(
                    woodlandPharma.getTelematikId().getValue())));
    woodlandPharma.attemptsTo(
        Verify.that(woodMessagesFromSina)
            .withExpectedType()
            .and(onlySenderWith(sina.getKvnr()))
            .isCorrect());
    sina.attemptsTo(
        Verify.that(sinaMessagesFromWoodland)
            .withExpectedType()
            .has(onlySenderWith(woodlandPharma.getTelematikId()))
            .isCorrect());
  }

  @TestcaseId("ERP_COMMUNICATION_GET_07")
  @ParameterizedTest(
      name =
          "[{index}] -> Ein {2}-Patient validiert, ob seine Nachrichten für {0} und"
              + " Belieferungsoption {1} abgerufen wurde!")
  @DisplayName(
      "Es muss geprüft werden, ob ein Patient kontrollieren kann, dass seine Nachrichten abgerufen"
          + " wurden")
  @MethodSource("getCommunicationTestComposer")
  void shouldSetSystemTimeByGetCommunication(
      PrescriptionAssignmentKind assignmentKind,
      SupplyOptionsType supplyOptionsType,
      InsuranceTypeDe insuranceType) {
    sina.changePatientInsuranceType(insuranceType);
    val task = prescribe(assignmentKind, sina);
    val disRequest =
        sina.performs(
            SendMessages.to(airportApo)
                .forTask(task)
                .asDispenseRequest(
                    CommunicationDisReqMessage.forV1()
                        .supplyOptionsType(supplyOptionsType)
                        .hint(
                            "Nachricht Nr. {0} zum testen des ErpFD bezüglich Communication: Hey"
                                + " patient, how are you? does the medicine takes an effect??")
                        .build()));
    val dispReqId = disRequest.getExpectedResponse().getIdPart();
    sina.attemptsTo(
        WaitAMoment.until(WAITING_TIME, TimeUnit.MILLISECONDS)
            .becauseOf(
                "for the moment we need to wait a bit until the messages are ready to become"
                    + " available"));
    val disReq2 = sina.performs(GetMessage.byId(new CommunicationGetByIdCommand(dispReqId)));
    sina.attemptsTo(
        Verify.that(disReq2).withExpectedType().has(emptyReceivedElement()).isCorrect());
    airportApo.performs(GetMessage.byId(new CommunicationGetByIdCommand(dispReqId)));

    val disReq3 = sina.performs(GetMessage.byId(new CommunicationGetByIdCommand(dispReqId)));
    sina.attemptsTo(
        Verify.that(disReq3).withExpectedType().has(presentReceivedElement()).isCorrect());
  }

  @TestcaseId("ERP_COMMUNICATION_GET_08")
  @ParameterizedTest(
      name =
          "[{index}] -> Die Apotheke prüft, ob die Antwort-Nachrichten für den {2}-Versicherten als"
              + " empfangen angezeigt wird")
  @DisplayName(
      "Es muss geprüft werden, dass beim Abruf einer Communication die System Zeit gesetzt wird")
  @MethodSource("getCommunicationTestComposer")
  @Tag("ANFERP2508")
  @WithTag("ANFERP2508")
  void shouldSetReceivedDatesProperly(
      PrescriptionAssignmentKind assignmentKind,
      SupplyOptionsType supplyOptionsType,
      InsuranceTypeDe insuranceType) {
    sina.changePatientInsuranceType(insuranceType);
    val task = prescribe(assignmentKind, sina);

    val postDispRequest =
        sina.performs(
            SendMessages.to(airportApo)
                .forTask(task)
                .asDispenseRequest(
                    CommunicationDisReqMessage.forV1()
                        .supplyOptionsType(supplyOptionsType)
                        .hint(
                            "Nachricht Nr. {0} zum testen des ErpFD bezüglich Communication: Hey"
                                + " patient, how are you? does the medicine takes an effect??")
                        .build()));
    sina.attemptsTo(
        Verify.that(postDispRequest).withExpectedType().has(emptyReceivedElement()).isCorrect());

    val dispReqId = postDispRequest.getExpectedResponse().getIdPart();
    sina.attemptsTo(
        WaitAMoment.until(WAITING_TIME, TimeUnit.MILLISECONDS)
            .becauseOf(
                "for the moment we need to wait a bit until the messages are ready to become"
                    + " available"));
    val sinasGetDispReq = sina.performs(GetMessage.byId(dispReqId));
    sina.attemptsTo(
        Verify.that(sinasGetDispReq).withExpectedType().has(emptyReceivedElement()).isCorrect());

    val airPortGetDispReq = airportApo.performs(GetMessage.byId(dispReqId));
    airportApo.attemptsTo(
        Verify.that(airPortGetDispReq)
            .withExpectedType()
            .has(presentReceivedElement())
            .isCorrect());

    val postReply =
        airportApo.performs(
            SendMessages.to(sina)
                .forTask(task)
                .asReply(
                    CommunicationReplyMessage.forV1()
                        .supplyOptionsType(supplyOptionsType)
                        .infoText("Hey patient, how are you? does the medicine takes an effect??")
                        .build(),
                    airportApo));
    airportApo.attemptsTo(
        Verify.that(postReply).withExpectedType().has(emptyReceivedElement()).isCorrect());

    val getReply1 = airportApo.performs(GetMessage.byId(postReply.getExpectedResponse()));
    airportApo.attemptsTo(
        Verify.that(getReply1).withExpectedType().has(emptyReceivedElement()).isCorrect());

    sina.attemptsTo(
        WaitAMoment.until(WAITING_TIME, TimeUnit.MILLISECONDS)
            .becauseOf(
                "for the moment we need to wait a bit until the messages are ready to become"
                    + " available"));

    // make sure sina has fetched the message in between
    val getAllMessages =
        sina.performs(
            GetMessages.fromServerWith(
                CommunicationSearch.getAllCommunications(SortOrder.DESCENDING)));
    sina.attemptsTo(
        Verify.that(getAllMessages)
            .withExpectedType()
            .and(
                containsCommunicationWithId(
                    postReply.getExpectedResponse().getIdPart(), ErpAfos.A_19520))
            .isCorrect());

    val getReply2 = airportApo.performs(GetMessage.byId(postReply.getExpectedResponse()));
    airportApo.attemptsTo(
        Verify.that(getReply2).withExpectedType().has(presentReceivedElement()).isCorrect());
  }

  @TestcaseId("ERP_COMMUNICATION_GET_09")
  @ParameterizedTest(
      name =
          "[{index}] -> Ein {2}-Patient prüft, dass seine Nachrichten für {0} und"
              + " Belieferungsoption {1} nach dem Abschluss durch die Apotheke noch bis zu 100 Tage"
              + " in der FD Version 1.20 abgerufen werden können!")
  @DisplayName(
      "Es muss geprüft werden, dass Communications nach einem Close noch bis zu 100 Tage in der FD"
          + " Version 1.20 abrufbar sind")
  @MethodSource("getCommunicationTestComposer")
  void shouldNotForbidGetCommunicationWhenClosed(
      PrescriptionAssignmentKind assignmentKind,
      SupplyOptionsType supplyOptionsType,
      InsuranceTypeDe insuranceType) {

    sina.changePatientInsuranceType(insuranceType);
    val task = prescribe(assignmentKind, sina);

    val disRequest =
        sina.performs(
            SendMessages.to(airportApo)
                .forTask(task)
                .asDispenseRequest(
                    CommunicationDisReqMessage.forV1()
                        .supplyOptionsType(supplyOptionsType)
                        .hint(
                            "Hey StammApotheke, mein Imodium ist alle, habt Ihr noch Vorräte vor"
                                + " Ort? Und wenn nicht einen großen Korken ??")
                        .build()));

    val dispReqId = disRequest.getExpectedResponse().getIdPart();
    sina.attemptsTo(Verify.that(disRequest).withExpectedType().isCorrect());

    airportApo.performs(
        ClosePrescription.acceptedWith(airportApo.performs(AcceptPrescription.forTheTask(task))));

    val communicationsOfPharmacy =
        airportApo.performs(GetMessage.byId(new CommunicationGetByIdCommand(dispReqId)));

    val communicationsOfPatient =
        sina.performs(GetMessage.byId(new CommunicationGetByIdCommand(dispReqId)));

    airportApo.attemptsTo(
        Verify.that(communicationsOfPharmacy)
            .withExpectedType(ErpAfos.A_20513)
            .hasResponseWith(returnCode(200))
            .isCorrect());

    sina.attemptsTo(
        Verify.that(communicationsOfPatient)
            .withExpectedType(ErpAfos.A_20513)
            .hasResponseWith(returnCode(200))
            .isCorrect());
  }

  @Tag("Reporting")
  @TestcaseId("ERP_COMMUNICATION_GET_10")
  @ParameterizedTest(
      name =
          "[{index}] -> Ein {2}-Patient prüft, dass seine Nachrichten für {0} und"
              + " Belieferungsoption {1} nach dem Senden durch die Apotheke möglichst schnell"
              + " abrufbar sind!")
  @DisplayName(
      "Es wird geprüft, wie lange der ErpFD benötigt um eingestellte Communications zum Abruf"
          + " bereit zu stellen")
  @MethodSource("getCommunicationTestComposer")
  void shouldMeasureTimeToGetCommunication(
      PrescriptionAssignmentKind assignmentKind,
      SupplyOptionsType supplyOptionsType,
      InsuranceTypeDe insuranceType) {

    randomPatient.changePatientInsuranceType(insuranceType);
    val task = prescribe(assignmentKind, randomPatient);

    sendMultipleReplyAndCount(airportApo, randomPatient, task, supplyOptionsType, 20);

    val start = Instant.now();
    val updatedMessages =
        ErpInteractionPoller.builder()
            .maxRetries(50)
            .waitTimeInMilliSeconds(250)
            .build()
            .poll(
                () ->
                    randomPatient.performs(
                        GetMessages.fromServerWith(CommunicationSearch.getNewCommunications())),
                getStpPollingByCommunicationMessage(
                    "Nachricht Nr. 19 zum testen des ErpFD bezüglich Communication:"));
    val duration = Duration.between(start, Instant.now());

    val result =
        format(
            "Polling der Communications ({0} / {1} / {2}) bis Nachricht Nr. 19 (20 von 20)"
                + " verfügbar war dauerte {3} ms",
            assignmentKind, supplyOptionsType, insuranceType, duration.toMillis());

    randomPatient.attemptsTo(Reporter.submitInformation(result));

    randomPatient.attemptsTo(
        Verify.that(updatedMessages)
            .withExpectedType()
            .hasResponseWith(returnCode(200))
            .and(
                containsCommunicationMessage(
                    "Nachricht Nr. 19 zum testen des ErpFD bezüglich Communication:"))
            .isCorrect());
  }

  private ErxTask prescribe(PrescriptionAssignmentKind assignmentKind, PatientActor actor) {
    return doc.performs(
            IssuePrescription.forPatient(actor)
                .ofAssignmentKind(assignmentKind)
                .withRandomKbvBundle())
        .getExpectedResponse();
  }

  private void sendMultipleDispenseRequestsAndCount(
      ErpActor sender,
      ErpActor receiver,
      ErxTask task,
      SupplyOptionsType supplyOptionsType,
      int numberOfMessages) {

    for (int i = 0; i < numberOfMessages; i++) {
      sender.performs(
          SendMessages.to(receiver)
              .forTask(task)
              .asDispenseRequest(
                  CommunicationDisReqMessage.forV1()
                      .supplyOptionsType(supplyOptionsType)
                      .hint(
                          format(
                              "Nachricht Nr. {0} zum testen des ErpFD bezüglich Communication: Ist"
                                  + " das Medikament No.1 heute noch verfügbar, liebe Apo"
                                  + " woodlandPharma?",
                              i))
                      .build()));
    }
  }

  private void sendMultipleReplyAndCount(
      ErpActor sender,
      ErpActor receiver,
      ErxTask task,
      SupplyOptionsType supplyOptionsType,
      int numberOfMessages) {
    for (int i = 0; i < numberOfMessages; i++) {
      sender.performs(
          SendMessages.to(receiver)
              .forTask(task)
              .asReply(
                  CommunicationReplyMessage.forV1()
                      .supplyOptionsType(supplyOptionsType)
                      .infoText(
                          format(
                              "Nachricht Nr. {0} zum testen des ErpFD bezüglich Communication: Hey"
                                  + " patient, how are you? does the medicine takes an effect??",
                              i))
                      .build(),
                  sender));
    }
  }
}
