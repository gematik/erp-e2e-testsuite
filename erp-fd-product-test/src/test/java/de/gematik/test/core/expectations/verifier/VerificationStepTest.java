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

import static org.junit.jupiter.api.Assertions.*;

import de.gematik.test.core.expectations.requirements.CoverageReporter;
import de.gematik.test.core.expectations.requirements.ErpAfos;
import lombok.val;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VerificationStepTest {

  @BeforeEach
  void setupReporter() {
    CoverageReporter.getInstance().startTestcase("not needed");
  }

  private static VerificationStep<String> stepFor(String expected) {
    return new VerificationStep.StepBuilder<String>(
            ErpAfos.A_19230.getRequirement(), "Text ist " + expected)
        .predicate(expected::equals)
        .accept();
  }

  @Test
  void shouldReturnTrueWhenPredicatePasses() {
    val step = stepFor("abc");
    assertTrue(step.test("abc"));
  }

  @Test
  void shouldReturnFalseWhenPredicateFails() {
    val step = stepFor("abc");
    assertFalse(step.test("xyz"));
  }

  @Test
  void shouldNotThrowOnFailingPredicateInTest() {
    val step = stepFor("abc");
    assertDoesNotThrow(() -> step.test("xyz"));
  }

  @Test
  void shouldReportPassedToCoverageReporter() {
    val step = stepFor("abc");
    step.test("abc");

    val report = CoverageReporter.getInstance().finishTestcase();
    assertEquals(1, report.get("passed").size());
    assertEquals(0, report.get("failed").size());
    assertEquals("A_19230", report.get("passed").get(0).get("id").asText());
  }

  @Test
  void shouldReportFailedToCoverageReporter() {
    val step = stepFor("abc");
    step.test("xyz");

    val report = CoverageReporter.getInstance().finishTestcase();
    assertEquals(0, report.get("passed").size());
    assertEquals(1, report.get("failed").size());
    assertEquals("A_19230", report.get("failed").get(0).get("id").asText());
  }

  @Test
  void shouldReportExactlyOnceViaApply() {
    val step = stepFor("abc");
    step.apply("abc");

    val report = CoverageReporter.getInstance().finishTestcase();
    assertEquals(1, report.get("passed").get(0).get("covered").asInt());
  }

  @Test
  void shouldThrowOnFailingPredicateInApply() {
    val step = stepFor("abc");
    assertThrows(AssertionError.class, () -> step.apply("xyz"));
  }
}
