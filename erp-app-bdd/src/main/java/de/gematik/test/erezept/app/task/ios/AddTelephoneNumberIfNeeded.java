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

package de.gematik.test.erezept.app.task.ios;

import de.gematik.test.erezept.app.abilities.UseTheApp;
import de.gematik.test.erezept.app.mobile.SwipeDirection;
import de.gematik.test.erezept.app.mobile.elements.ContactScreen;
import de.gematik.test.erezept.app.mobile.elements.OrderOverviewScreen;
import de.gematik.test.erezept.screenplay.util.SafeAbility;
import lombok.val;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;

public class AddTelephoneNumberIfNeeded implements Task {

  @Override
  public <T extends Actor> void performAs(T actor) {
    val app = SafeAbility.getAbility(actor, UseTheApp.class);
    app.swipeIntoView(SwipeDirection.UP, OrderOverviewScreen.ADDRESS_TITLE);
    if (app.isDisplayed(OrderOverviewScreen.MISSING_PHONE_NUMBER_BANNER)) {
      app.tap(OrderOverviewScreen.EDIT_ADDRESS_BUTTON);
      app.input("1706023566", ContactScreen.CONTACT_ADDRESS_TELEPHONE_NUMBER_INPUT);
      app.tap(ContactScreen.SAVE_CONTACT_BUTTON);
    }
  }

  public static AddTelephoneNumberIfNeeded fromTheOrderOverview() {
    return new AddTelephoneNumberIfNeeded();
  }
}
