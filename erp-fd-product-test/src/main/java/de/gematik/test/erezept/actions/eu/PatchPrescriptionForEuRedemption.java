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

package de.gematik.test.erezept.actions.eu;

import de.gematik.test.erezept.ErpInteraction;
import de.gematik.test.erezept.actions.ErpAction;
import de.gematik.test.erezept.actors.PatientActor;
import de.gematik.test.erezept.client.usecases.TaskPatchCommand;
import de.gematik.test.erezept.fhir.builder.eu.EuPatchTaskInputBuilder;
import de.gematik.test.erezept.fhir.r4.erp.ErxTask;
import de.gematik.test.erezept.fhir.values.TaskId;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.val;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.core.steps.Instrumented;
import net.serenitybdd.screenplay.Actor;

// constructor is instrumented instantiated
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class PatchPrescriptionForEuRedemption extends ErpAction<ErxTask> {

  private final TaskId taskId;

  @Override
  @Step("{0} gibt die Verordnung #taskId für die EU-Einlösung frei (Patch Prescription)")
  public ErpInteraction<ErxTask> answeredBy(Actor actor) {
    val patient = (PatientActor) actor;

    val parameters = EuPatchTaskInputBuilder.builder().build();

    val cmd = new TaskPatchCommand(taskId, parameters);
    return performCommandAs(cmd, patient);
  }

  public static PatchPrescriptionForEuRedemption of(TaskId taskId) {
    return new Instrumented.InstrumentedBuilder<>(
            PatchPrescriptionForEuRedemption.class, new Object[] {taskId})
        .newInstance();
  }
}
