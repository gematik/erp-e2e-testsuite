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

package de.gematik.test.erezept.app.mobile.elements;

import io.appium.java_client.AppiumBy;
import java.util.function.Supplier;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.openqa.selenium.By;

@Getter
@RequiredArgsConstructor
public enum MessageScreen implements PageElement {
  MESSAGES_LIST("Message Item", () -> AppiumBy.accessibilityId("ord_txt_list_item")),
  PRESCRIPTION_ELEMENT("Prescription Element", () -> AppiumBy.accessibilityId("msg_txt_chips")),
  BACK_TO_MESSAGE_SCREEN(
      "Back to Message Screen from a message", () -> AppiumBy.name("Nachrichten")),
  E_REZEPT_APP_TEAM_MESSAGE(
      "E-Rezept App Team Message Title", () -> AppiumBy.name("Ihr E-Rezept App Team")),
  SHOW_CHARGE_ITEM_BUTTON("Show Charge Item", () -> AppiumBy.name("Apothekenrechnung anzeigen"));

  private final String elementName;
  private final Supplier<By> iosLocator;

  @Override
  public Supplier<By> getAndroidLocator() {
    return () -> null;
  }
}
