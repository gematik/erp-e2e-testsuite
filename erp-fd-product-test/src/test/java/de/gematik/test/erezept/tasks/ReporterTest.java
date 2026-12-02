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

package de.gematik.test.erezept.tasks;

import static org.junit.jupiter.api.Assertions.*;

import lombok.val;
import net.serenitybdd.screenplay.actors.Cast;
import net.serenitybdd.screenplay.actors.OnStage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ReporterTest {

  @BeforeEach
  void init() {
    OnStage.setTheStage(new Cast() {});
  }

  @AfterEach
  void tearDown() {
    OnStage.drawTheCurtain();
  }

  @Test
  void shouldCreateInstrumentedTaskViaFactoryMethod() {
    val task = Reporter.submitInformation("Unit-Test");
    assertNotNull(task);
    assertNotEquals(
        Reporter.class, task.getClass(), "factory should return an instrumented subclass");
  }

  @ParameterizedTest(name = "information: \"{0}\"")
  @NullAndEmptySource
  @ValueSource(
      strings = {
        "Rezept wurde erfolgreich eingelöst",
        "   ",
        "äöü-Sonderzeichen",
        "a very long information text with many words to report",
        "{0} placeholder-like text",
        "'quoted' text"
      })
  void shouldBePerformableByActorForAnyInformation(String information) {
    val actor = OnStage.theActorCalled("Tester");
    val task = Reporter.submitInformation(information);
    assertDoesNotThrow(() -> actor.attemptsTo(task));
  }

  @ParameterizedTest(name = "direct performAs with: \"{0}\"")
  @NullAndEmptySource
  @ValueSource(strings = {"Bericht", "{1} {2}"})
  void shouldPerformDirectlyWithActor(String information) {
    val actor = OnStage.theActorCalled("Tester");
    val task = Reporter.submitInformation(information);
    assertDoesNotThrow(() -> task.performAs(actor));
  }

  @Test
  void shouldBePerformableMultipleTimes() {
    val actor = OnStage.theActorCalled("Tester");
    val task = Reporter.submitInformation("wiederholter Bericht");
    assertDoesNotThrow(() -> actor.attemptsTo(task, task, task));
  }

  @Test
  void shouldBePerformableByDifferentActors() {
    val first = OnStage.theActorCalled("Alice");
    val second = OnStage.theActorCalled("Bob");
    val task = Reporter.submitInformation("Bericht für mehrere Akteure");
    assertDoesNotThrow(() -> first.attemptsTo(task));
    assertDoesNotThrow(() -> second.attemptsTo(task));
  }
}
