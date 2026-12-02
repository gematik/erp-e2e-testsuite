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

import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import lombok.val;
import net.serenitybdd.screenplay.actors.Cast;
import net.serenitybdd.screenplay.actors.OnStage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

class WaitAMomentTest {

  @BeforeEach
  void init() {
    OnStage.setTheStage(new Cast() {});
  }

  @AfterEach
  void tearDown() {
    OnStage.drawTheCurtain();
  }

  static Stream<Arguments> waitingTimesWithUnits() {
    return Stream.of(
        Arguments.of(10, TimeUnit.NANOSECONDS, 0L),
        Arguments.of(10, TimeUnit.MICROSECONDS, 0L),
        Arguments.of(50, TimeUnit.MILLISECONDS, 50L),
        Arguments.of(1, TimeUnit.SECONDS, 1000L));
  }

  @ParameterizedTest(name = "wait {0} {1}")
  @MethodSource("waitingTimesWithUnits")
  void shouldWaitAtLeastGivenTimeForEachUnit(int time, TimeUnit unit, long expectedMinMillis) {
    val actor = OnStage.theActorCalled("Tester");
    val task = WaitAMoment.until(time, unit);

    val start = System.nanoTime();
    actor.attemptsTo(task);
    val elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

    assertTrue(
        elapsedMillis >= expectedMinMillis,
        () -> "elapsed " + elapsedMillis + "ms but expected at least " + expectedMinMillis + "ms");
  }

  @ParameterizedTest(name = "zero wait with {0}")
  @EnumSource(TimeUnit.class)
  void shouldNotFailOnZeroWaitingTimeForAnyUnit(TimeUnit unit) {
    val actor = OnStage.theActorCalled("Tester");
    val task = WaitAMoment.until(0, unit);
    assertDoesNotThrow(() -> actor.attemptsTo(task));
  }

  @ParameterizedTest(name = "negative wait {0}")
  @ValueSource(ints = {-1, -100, Integer.MIN_VALUE})
  void shouldNotFailOnNegativeWaitingTime(int time) {
    val actor = OnStage.theActorCalled("Tester");
    val task = WaitAMoment.until(time, TimeUnit.MILLISECONDS);
    assertDoesNotThrow(() -> actor.attemptsTo(task));
  }

  @Test
  void shouldCreateInstrumentedTaskViaFactoryMethod() {
    val task = WaitAMoment.until(5, TimeUnit.MILLISECONDS);
    assertNotNull(task);
    assertNotEquals(
        WaitAMoment.class, task.getClass(), "factory should return an instrumented subclass");
  }

  @ParameterizedTest(name = "reason: \"{0}\"")
  @NullAndEmptySource
  @ValueSource(
      strings = {"warte auf Backend", "   ", "äöü-Sonderzeichen", "a very long reason text"})
  void shouldReturnSameInstanceForBecauseOf(String reason) {
    val task = WaitAMoment.until(1, TimeUnit.MILLISECONDS);
    val result = task.becauseOf(reason);
    assertSame(task, result);
  }

  @Test
  void shouldBePerformableByActor() {
    val actor = OnStage.theActorCalled("Tester");
    val task = WaitAMoment.until(10, TimeUnit.MILLISECONDS).becauseOf("Unit-Test");

    val start = System.nanoTime();
    assertDoesNotThrow(() -> actor.attemptsTo(task));
    val elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

    assertTrue(elapsedMillis >= 10, () -> "elapsed " + elapsedMillis + "ms but expected >= 10ms");
  }

  @Test
  void shouldPerformDirectlyWithActor() {
    val actor = OnStage.theActorCalled("Tester");
    val task = WaitAMoment.until(1, TimeUnit.MILLISECONDS);
    assertDoesNotThrow(() -> task.performAs(actor));
  }
}
