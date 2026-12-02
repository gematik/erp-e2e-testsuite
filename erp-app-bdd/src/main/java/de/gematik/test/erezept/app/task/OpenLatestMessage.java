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

package de.gematik.test.erezept.app.task;

import de.gematik.test.erezept.app.abilities.UseIOSApp;
import de.gematik.test.erezept.app.mobile.ListPageElement;
import de.gematik.test.erezept.app.mobile.elements.BottomNav;
import de.gematik.test.erezept.app.mobile.elements.MessageScreen;
import de.gematik.test.erezept.common.screenplay.util.SafeAbility;
import lombok.RequiredArgsConstructor;
import lombok.val;
import net.serenitybdd.screenplay.Actor;
import net.serenitybdd.screenplay.Task;

@RequiredArgsConstructor
public class OpenLatestMessage implements Task {

  @Override
  public <T extends Actor> void performAs(T actor) {
    val app = SafeAbility.getAbility(actor, UseIOSApp.class);

    // Note: it can take a while to display the pharmacy messages
    app.pauseApp();

    app.tap(BottomNav.MESSAGES_BUTTON);
    var messageElement = ListPageElement.forElement(MessageScreen.MESSAGES_LIST, 0);
    app.tap(messageElement);

    // if this is a message from E-Rezept App Team -> open the second message
    if (app.isDisplayed(MessageScreen.E_REZEPT_APP_TEAM_MESSAGE)) {
      app.tap(MessageScreen.BACK_TO_MESSAGE_SCREEN);
      messageElement = ListPageElement.forElement(MessageScreen.MESSAGES_LIST, 1);
      app.tap(messageElement);
    }
  }

  public static OpenLatestMessage fromMainScreen() {
    return new OpenLatestMessage();
  }
}
