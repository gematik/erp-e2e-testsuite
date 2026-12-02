# Release Notes ERP E2E Testsuite

## Release 1.12.0

* erp-fd-product-test:
    - implement Toggle to setup waiting time for specific Communication Tests
    - implement Reporter-Task to Print specific Information into Report
    - implement Verifier to check if contained Medication in Medication (UseCas KPG) has ATC-Coding with specific
      Version
    - adapt Constructors Instantiation of "Actions" to InstrumentedBuilder to activate better Reporting in Serenity
    - add new testcase for eu patch prescription.
    - add Testcase to verify Equality of DosageDgMP in Dispensation and CarbonCopy for T-Prescriptions

* erp-e2e:
    - move fdv Steps from Test-Directory to Main-Directory

* erp-eml:
    - add medicalProduct to EpaFhirFactory to map EpaMedicalProduct Medication as EpaMedication

## Release 1.11.0

    # become burned

## Release 1.10.0

* erp-fhir:
    - delete de.gematik.erezept-workflow.r4-1.3 & 1.4 cause they died a year ago
        - depended Profile, depended examples and depended switches are deleted
* erp-client
    - implement authentication with Gesundheits-ID for FdV clients

## Release 1.9.0

* erp-fd-product-test:
    - implement a generic PollingWrapper to Poll e. g. auditevents to stabilize Testruns
    - implement negative testcases for reply v3 communication
    - implement negative testcases for dispReq v3 communication

## Release 1.8.0

* primsys-bbd:
    - Moved the OCSP URL from ActivateTaskQesIT to the central configuration
    - Remove PSP client configuration and related code

* erp-fhir:
    - add de.gematik.erezept-workflow.r4-1.6.4
        * contained dependencies change:
            - de.gematik.epa.medication-1.3.2 -> 1.3.4
            - de.gematik.ti-1.2.0 -> 1.3.1
            - de.gematik.epa-1.3.1

* erp-fd-product-test:
    - implement generic polling Wrapper
    - implement Testcase to generate FHIR objects using StructureMaps and compere the Result with Erp-FD generated
      Result

## Release 1.7.0

* erp-bdd-common
    - ProvidePatientBaseData has been updated to to build communicationV3 payloads
        - Available by calling patient.communicationFakerV3ForOrder ()
    - PharmacyActor got some useful CommunicationPayloadV3 Faker Methods

* erp-client:
    - extend erpclient to generate erp requests with invalid idptoken

* erp-fd-product-test:
    - implement negativ testcase with invalid idptoken
    - extend patch operation testcases for afo A_28910
    - implement negative testcases for eu close endpoint to test the dispensation informations (prescription id and
      kvnr)
    - implement testcases for eu close endpoint to test the dispensation informations in epa mock client
    - Tested JSON character transformation for the EPA Exporter

* erp-fhir:
    - add kbv.ita.erp 1.4.4 (and dependencies)
    - add communication-payload faker to PatientActor und PharmacyActor for easy communicationV3 building

* CICD:
    - Umbau der InternalRelease.Jenkinsfile (-pipeline), diese sollte jetzt mit einem Befehl alle releases durchführen,
      die gebraucht werden.

## Release 1.6.0

* primsys-bbd:
    - add Testcase to set DosageDgMP information in E2E usecase and adapt CloseInputOperation Mapper to compute the
      information

* erp-fhir:
    - update ErpWf 1.6.1 -> 1.6.2
    - update EU de.gematik.erezept.eu-1.1.1 -> 1.1.2
    - update Kbv.ita.erp 1.4.1 -> 1.4.2
    - update kbv.ita.for 1.3.0 -> 1.3.1
        - (+) dependencies
    - update FHIR modul to adapt v3 communication payload

* erp-fd-product-test:
    - implement toggle to switch DMPKKennzeichentabelle https://applications.kbv.de/S_KBV_DMP_V1.07.xhtml active from
      01.10.26
    - implement toggle to switch Darreichungsform https://applications.kbv.de/S_KBV_DARREICHUNGSFORM_V1.16.xhtml active
      form 01.07.26
    - implement testcases for Communication v3 payload
    - implement negativ testcases (role authorisation ) for chargeitem
    - implement ability and question for popp-token testcases
    - implement negativ testcases (role authorisation ) for auditevent
    - implement testcases for GET /Subscription
* erp-client:
    - extract konnektor functionality and move to Bricks, now imported as dependency

## Release 1.5.0

* upgrade to JAVA 21
* konnektor-client:
    - Extracted and migrated to dedicated [bricks (lib-bbriccs)](https://github.com/gematik/lib-bbriccs) library
    - Reduces dependencies within the erp-e2e testsuite

* erp-fhir:
    - delete ErpWorkflow version 1.2 & 1.3 cause they died a year ago

* erp-fd-product-test:
    * implement t-rezept testcase (close operation) to check, after sending a request to bfarm, whether the access token
      is present

## Release 1.4.0

* erp-fhir:
    - implement TimingRepeatBuilder and Adapt DosageDgmpBuilder to handle TimingRepeat with several Values and
      boundsDuration
    - move DosageDgmp to Epa-FHIR and Implement equals () to compare Values contained in DosageAndRate an
      TimimngComponent
    - move DosageDgmpBuilder to Epa-FHIR and adapt it to handle DosageAndRate and TimingComponent with several values
      and boundsDuration
    - move TimingRepeatBuilder to Epa-FHIR and adapt it to handle TimingRepeat with several Values and boundsDuration


* erp-fd-product-test:
    * add Verifier and Tests for DosageDgmp Values in Epa-FHIR-Objects
    * add Testcases for DosageDgmp in Epa-FHIR-Object
    * add Testcase for activate operation to test task process parameters

* primsys-bbd:

- adapt PrescriptionDataMapper to handle DosageInstructions in Kbv.ita.erp Version 1.4.x with several
  DosageInstruction-TimingRepeats with several values and boundsDuration

## Release 1.3.0

* erp-fhir:
    - add ProfileViews for Gematik WF 1.6.1 - erp-workflow valid from 01.07.26
    - add ProfileViews for KBV.ITA.ERP 1.4.1 - kbv.ita.erp-1.4.1
    - adapt Builder & Faker to handle new ProfileVersions
    - adapt KbvErpBundleFaker && KbvErpMedicationRequestFaker/Builder to build and handle Teratogenic-Prescriptions
    - expand MedicationCategory with Value 02 for Teratogenic-Prescriptions
    - refactor GemMedicationBuilders by moving version setter to constructor to resolve side effects

* erp-fd-product-test:
    - Implement test cases for create t-rezept prescription
    - Implement test cases for activate t-rezept prescription
    - Adapt IssuePrescription to activate FlowType 166
    - Implement testcases for dispense t-rezept prescription
    - Implement testcases for send t-rezept communication
    - Implement testcases for exporting T-Prescriptions to EpaAS
    - Implement test cases for requirement A_27767-01
    - Implement testcases for dispense t-rezept prescription

* erp-t-rezept:
    - Implement T Register Mock Client

## Release 1.1.0

* erp-client:
    - add X-erp-client & X-erp-user header values for NCPeH
    - add Commands to set and revoke EuConsent (@NCPeH)
    - add Commands to send EuAccessPermission (@NCPeH)
    - add Commands to send EuGetPrescriptionInput (@NCPeH)
    - add Command to send EuCloseInputPostCommand (NCPeH)
    - add Command and QueryBuilder to GetEuMedicationDispenseBundle as EuMedicationDispenseGetCommand
    - add Builder and ObjectClasses to generate EuAccessPermissionObjects
    - update the testcases of OCSP- And Cert-List in OCSPListAndCertListHeaderIT

* erp-fd-product-test:
    - Implement testcases for EU Consent
    - Implement testcases for EU Access Permission
    - Implement testcases for setting the marker for redemption in EU
    - Implement testcases for filters in the EU redeemable prescriptions
    - Implement testcases close Prescriptions in the EU
    - Implement Reply-Communication-Testcase for DiGA
    - Implement testcase for different insurance types
    - Implement testcase for oid_institution-vorsorge-reha test identity
    - Implement testcases for get use case for DiGA
    - Implement testcase for DeleteCommunication purpose

* erp-fhir:
    - add Builder and ObjectClasses to generate EuAccessPermissionObjects
    - add Builder and ObjectClasses for EuPractitionerRole, EuPractitioner, EuMedication, EuMedicationDispense,
      EuOrganization, EuDispenseCloseOperationInput, EuMedicationDispenseBundle,
    - add Builder and ObjectClasses for GemErpMedicationKombiPkg
    - add Profiles for de.gematik.erezept-workflow.r4-1.6.1
    - add Profiles for kbv.ita.erp-1.4.0
    - needs HAPI 8.6.1 from now


* erp-eml:
    - add Builder and ObjectClasses for EpaMedPharmaceuticalProduct, EpaIngredientCode

## Release 1.0.0

* erp-fhir:
    - add EuConsentBuilder for NCPeH
    - add Builder and ObjectClasses to generate EuAccessPermission-Resources
    - add Builder and ObjectClasses to generate EuGetPrescriptionInput-Resources
    - Remove FHIR profile view `1.1.1`
    - add GemErpMedCompoundingBuilder and GemErpMedicationCompoundingFaker
    - add GemErpMedicationIngredientBuilder and GemErpMedicationIngredientFaker
    - add GemErpMedicationFreeTextBuilder and GemErpMedicationFreeTextFaker
    - add GemErpMedicationCompoundingBuilder and GemErpMedicationCompoundingFaker
    - add new FHIR profile version 1.5.2 for `de.gematik.erezept-workflow.r4`
    - add new FHIR profile version 1.5.2 for `de.gematik.erezeptabgabe.r4`
    - add new FHIR profile version 1.5.2 for `de.gematik.eps.r4`
    - adapt builder and faker for KbvErpMedications to support new FHIR profile version 1.5.2
    - reduce the FHIR profile version 1.3.0 for `de.gematik.erezept-workflow.r4`
    - reduce the FHIR profile version 1.2.0 for `de.gematik.erezept-workflow.r4`
    - reduce switches for FHIR profile version 1.3.0 and 1.2.0
    - update erp-configuration to use ErpWorkFlowVersion 1.5.2 instead of 1.5.0
    - add EuGrandAccess Builder
    - add EuPatchTaskInputBuilder and TaskPatchCommand
* erp-client:
    - add EuGrandAccess Commands (Post/GET/DELETE)
    - add EuConsent Commands

* primsys-bbd:
    - for Workflow 162 add new FeatureFile for "diga_usecase" with Tasks and Questions

## Release 0.13.0

* erp-eml:
    - adapt CheckEpaOpProvideDispensation to handle medicationDispenses in Profile 1.3.0 and 1.4.0
* erp-fhir:
    - Update `de.abda.erezeptabgabedatenpkv` to version 1.3.0
* erp-e2e:
    - Add new testcases for C_11881 and C_12143 (Feature Egk in der Apotheke)
    - Add IssueDiGAPrescription for workflow 162
    - Add a new actor type for health insurers as a prerequisite for DiGA use cases.
* erp-fd-product-test:
    - Add new testcases C_12162 and C_12143 (Feature Egk in der Apotheke)
    - Add a new actor type for health insurers as a prerequisite for DiGA use cases.
* primsys-rest:
    - Add a new actor type for health insurers as a prerequisite for DiGA use cases.
* smartcard:
    - add two HBAs without TelematikId in QES Certificates.

## Release 0.10.0

Module:

* erp-e2e:
    - MedicationDispense in ErpProfile version 1.4.0 is enabled in E2E scope while using gematik-Medication and
      ErpDispense in parameter structure
* erp-fd-product-test:
    - Adapted the TestSzenario to validate the availability of PUE and LYE
    - Add toggle to activate Validation for PUE and LYE
    - GemErpMedicationBuilder got a "from ()" Method to map KbvMedications to GemErpMedication in types of: ingredient,
      compounding, freetext and PZN. you´ll need it to transfer Medications from Version 1.3 and below up to 1.4.x

* erp-fhir:
    - Extension of the key table "Darreichungsform" to include "PUE - Pulver zum Einnehmen" and "LYE - Lyophilisat zum
      Einnehmen"
* smartcard:
    - Adding test identities for DIGA and Egk to the pharmacy

## Release 0.9.1

Module:

* erp-eml:
    - new Epa-Resources available, for Example EpaMedication, EpaMedicationDispense, EpaMedicationRequest,
      EpaOrganisation, EpaPractitioner, ErpPrescriptionId, RxPrescriptionId, EpaOpCancelDispensation,
      EpaOpCancelPrescription, EpaOpProvideDispensation, EpaOpProvideDispensation
    - add Verifier for Eml-MedicationDispense
    - EpaFhir Version 1.0.3
* erp-fd-product-test:
    - new Testcase for epa-op-provide-prescription-erp-input-parameters with 6 validators for
      epa-op-provide-prescription-erp-input-parameters
    - new Testcase for epa-op-provide-dispensation-erp-input-parameters with 5 validators for
      epa-op-provide-prescription-erp-input-parameters
    - Add two verifiers for epa-op-cancel-prescription-erp-input-parameters
    - Add two verifiers for epa-op-cancel-dispensation-erp-input-parameters
    - new Testcases for epa-op-cancel-prescription-erp-input-parameters
* primsys-rest:
    - Faker REST-API for FHIR-Resources
* Remote FdV
    - Add status in-progress and cancelled to the prescription scheme
    - Add lastMedicationDispense (date-time) to the prescription scheme
* erp-e2e
    - refactored IssuePrescription to build different medicationTypes in E2E Testsuite

## Release 0.8.1

Module:

* erp-eml:
    - Add new Module named epa-eml to test and validate Epa-Fhir content
    - this Module contains an EpaFhirFactory Class, in which the B²ric²s validator is accessible and configurable with
      src/main/resources/fhir/configuration.yaml
    - also the first profiles and Examples are stored
    - Implement epa-mock-client for ePa-Mock
    - Implement polling logic in the ePa mock client for the downloadRequestByKvnr and downloadRequestByPrescriptionId
      functions.
    - Implement epa-mock-client for ePa-Mock
* erp-client:
    - GetOcspRequestParamBuilder to use in GetOCSPRequest
    - C_11530: add generic BundlePagingCommand to get previous or next bundleSet based on specific bundle
    - add QueryParam extracting Method to IQueryParameters
    - extends SearchQueryBuilder in IQueryParameter
    - add QueryParams builder in IQueryParameters for whenHandedOver, whenPrepared, fromPerformer, withOffset, -Count,
      -Sort
    - C_11574: split $dispense and $close operation to do both separately.
    - C_11574: add DispenseOperation and CloseOperation to handle Dispense and Close operations separate
    - C_11574: add new dispense operation without sending a Secret for special Testcases
* erp-fd-product-test:
    - add action GetOCSPRequest to call Certificate from FD for C_11598
    - add action GetTslList to download filter it.
    - add StoreChargeItem with minimal Builder in Pr-Test for C_11617
    - C_11530: add generic DownloadBundle Question
    - C_11530: add GenericBundleVerifier to use on SearchSetBundles for basic BundleStructures
    - C_11530: extends TaskBundleVerifier to handle SearchSetBundles and compare their entries and relations
    - C_11530: add MedicationRequestVerifier to handle MedicationRequests and compare their entries and relations
    - extends CommunicationBundleVerifier to handle SearchSetBundles and compare their entries and relations
    - Extension of the key table "Darreichungsform" to include "Injektions- und Infusionsdispersion (IID)" and "Lösung
      zur intravesikalen Anwendung (LIV)"
    - Implenmented TestSzenario to validate the availability of IID and LIV
    - Add toggle to activate Validation for IID and LIV
    - Implemented TestScenario to test if the KbvBundle without MedicationRequest resource and using MedicationCategory
      different than 00 the FHIR response is equal to 400.
* erp-fhir-fuzzing:
    - Add Manipulator to handle different entries in the KbvBundle.
* erp-fhir:
    - add FHIR E-Rezept Workflow Version 1.3 (de.gematik.erezept-workflow.r4)
* primsys-rest:
    - Communication search endpoint for pharmacies
    - Communication replyWithSender Endpoint &sender=<value>

* konnektor-client:
    - upgrade from `javax.ws` to `jakarta.ws`
* openapi:
    - update ErpTestDriver OpenAPI specification to version 1.0.1

* primsys-bbd:
    - Add new FeatureFile for "Zeitnahe Bereitstellung" with Tasks and Questions

## Release 0.7.0

Implemented Features:

- PrimSysRest - Add a new Endpoint (pharm{id}/withEvidence) to call a list of prescriptions that fits to the given
  evidence
- Add verification steps, to check if Receipts has "fullUrl as urn:uuid", references in composition as "urn:uuid"
- C_11669 - Extends test cases for the feature “Egk in der Pharmacy” with PN3
- C_11595 - Add test case to verify that only e-prescriptions with workflow 160 are retrieved with the feature "eGK in
  pharmacy"
- Implemented _anonymization_ feature for KBV-Bundles in `erp-cli-fhir`
- Implenmented TestSzenario to validate QES-HASH from activated Prescription and Receipt-Binary
- C_11582: Add toggle to activate Validation for ANR-Validation in Error-Configuration
- Add Manipulators in KbvBundleManipulatorFactory.class for MedicationCategory, MedicationType, StandardSize and
  Darreichungsform
- Add actions for RejectConsent, ReadConsent, DeposeConsent, extends their Builder classes and Constructors, add
  Verifier for Consent
- CR0071: Extension of the key table "Darreichungsform" to include "Lyophilizate for the preparation of a solution for
  infusion"
- Add action "GetMessage" (as Communications)
- Add actions to call the endpoints OCSPList and CertList from Backend

## Release 0.6.0

Implemented Features:

- TSERP-8: Create different medication types (Medication_Ingredient, Medication_Free_Text und Medication_Compounding)
- TMD-2341: OpenAPI for test drivers of the FdVs
- Implements Testcases to check if PZN, ANR, IKNR, KVNR will validate correctly

## Release 0.5.0

Implemented Features:

- `primsys-rest-client` for `primsys-rest-server` with common DTOs from `primsys-rest-data`
- Renewal of the certificates for Dr. Schraßer because the QES certificates have expired
- Change the default signature and encryption algorithm from RSA to ECC
- Implement configuration for `STRICT`  and `PEDANTIC` FHIR-Validation
- C_11467: Add test cases to verify that the E-Rezept Fachdienst does not return an AccessCode if the pharmacist changes
  the ChargeItem
- C_11399: Add test cases to verify that the AccessCode is not contained in the ChangeItem if it has been changed by the
  pharmacist
- Upgrade Kbv Fhir Package kbv.ita.erp to 1.1.2
- C_11498: Add test cases to verify that the E-Rezept Fachdienst does check identifier KVNR for insured persons

## Release 0.4.0

Implemented Features:

- Implement test cases for the feature "eGK in the pharmacy"
- Improve PKV test cases
- Further development of test data generation, especially for the prescription data set, based on fuzzing concepts
- Improved Fhir Validation of Collection and Searchset Bundles which contain resources from different profile versions
- Implement alternative payor in case of VersicherungsArt BG (Berufsgenossenschaft)

## Release 0.3.0

Implemented features:

- Fhir Profile Support for KBV, DAV, GKV, PKV and gematik for the generation of test data and validation of fhir
  resources from July 1, 2023
    - An overview of the Fhir profile versions can be found
      at https://github.com/gematik/api-erp/blob/master/docs/erp_fhirversion.adoc#%C3%BCbersicht-timeline
- Refactoring of the smartcard module
- Expansion of test cases of the test preparation for the admission tests for the e-prescription service for version
  1.9.0

## Release 0.2.0

Implemented features:

- Additional test cases (E2E and product tests) for the feature "Egk in the pharmacy" are implemented
- Support different versions of fhir profiles for validation and generation of fhir resources
- Migration to Java 17

## Release 0.1.3

This is the initial release of the erp e2e testsuite and their modules. For usage instructions and further information
please look at [README.md](README.md)

Implemented features:

- Test scenarios for the e-prescription Worfklow 160 are specified and implemented
- Test scenarios for the e-prescription Worfklow 169 are specified and implemented
- Test scenarios for the e-prescription Worfklow 200 are specified and implemented (Expansion Stage 1)