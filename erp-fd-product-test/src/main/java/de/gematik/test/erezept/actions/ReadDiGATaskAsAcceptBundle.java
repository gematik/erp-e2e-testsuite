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

package de.gematik.test.erezept.actions;

import de.gematik.test.erezept.ErpInteraction;
import de.gematik.test.erezept.client.usecases.TaskGetByIdAsAcceptBundleCommand;
import de.gematik.test.erezept.fhir.r4.erp.ErxAcceptBundle;
import de.gematik.test.erezept.fhir.values.AccessCode;
import de.gematik.test.erezept.fhir.values.TaskId;
import de.gematik.test.erezept.screenplay.util.DmcPrescription;
import lombok.AllArgsConstructor;
import lombok.val;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.core.steps.Instrumented;
import net.serenitybdd.screenplay.Actor;

@AllArgsConstructor
public class ReadDiGATaskAsAcceptBundle extends ErpAction<ErxAcceptBundle> {

  private final TaskId taskId;
  private final AccessCode accessCode;

  public static ReadDiGATaskAsAcceptBundle fromDmc(DmcPrescription dmc) {
    return new Instrumented.InstrumentedBuilder<>(
            ReadDiGATaskAsAcceptBundle.class, new Object[] {dmc.getTaskId(), dmc.getAccessCode()})
        .newInstance();
  }

  @Override
  @Step("{0} liest den Task mit der ID #taskId und dem AccessCode #accessCode als AcceptBundle aus")
  public ErpInteraction<ErxAcceptBundle> answeredBy(Actor actor) {
    val cmd = new TaskGetByIdAsAcceptBundleCommand(taskId, accessCode);
    return performCommandAs(cmd, actor);
  }
}
