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

package de.gematik.test.erezept.actions.chargeitem;

import static java.text.MessageFormat.format;

import de.gematik.bbriccs.fhir.codec.EmptyResource;
import de.gematik.test.erezept.ErpInteraction;
import de.gematik.test.erezept.actions.ErpAction;
import de.gematik.test.erezept.client.usecases.ChargeItemDeleteCommand;
import de.gematik.test.erezept.fhir.values.PrescriptionId;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import lombok.val;
import net.serenitybdd.annotations.Step;
import net.serenitybdd.core.steps.Instrumented;
import net.serenitybdd.screenplay.Actor;

@Slf4j
@RequiredArgsConstructor
public class DeleteChargeItemById extends ErpAction<EmptyResource> {
  private final PrescriptionId prescriptionId;

  public static DeleteChargeItemById withId(PrescriptionId prescriptionId) {
    return new Instrumented.InstrumentedBuilder<>(
            DeleteChargeItemById.class, new Object[] {prescriptionId})
        .newInstance();
  }

  @Override
  @Step("{0} löscht das ChargeItem mit der ID #prescriptionId")
  public ErpInteraction<EmptyResource> answeredBy(Actor actor) {
    val interaction = this.performCommandAs(new ChargeItemDeleteCommand(prescriptionId), actor);
    log.info(format("Deleted ChargeItem with ID: {0} !", prescriptionId));
    return interaction;
  }
}
