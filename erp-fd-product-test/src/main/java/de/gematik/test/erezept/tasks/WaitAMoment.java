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

import static java.text.MessageFormat.format;

import java.util.concurrent.TimeUnit;
import lombok.AllArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.core.steps.Instrumented;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;

@AllArgsConstructor
@Slf4j
public class WaitAMoment implements Task {

  private final Integer waitingTime;
  private final TimeUnit timeUnit;

  @SneakyThrows
  @Override
  @Step("{0} wartet #waitingTime #timeUnit")
  public <T extends Actor> void performAs(T actor) {
    timeUnit.sleep(waitingTime);
  }

  public static WaitAMoment until(int timeToWait, TimeUnit timeUnit) {
    return new Instrumented.InstrumentedBuilder<>(
            WaitAMoment.class, new Object[] {timeToWait, timeUnit})
        .newInstance();
  }

  public WaitAMoment becauseOf(String reason) {
    log.info(format("Warten wegen: {0} für {1} {2}", reason, waitingTime, timeUnit));
    return this;
  }
}
