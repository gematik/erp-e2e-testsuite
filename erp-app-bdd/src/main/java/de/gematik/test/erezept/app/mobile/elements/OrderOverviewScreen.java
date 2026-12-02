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
public enum OrderOverviewScreen implements PageElement {
  ASSIGN_TO_PHARMACY_BUTTON(
      "Assign Prescription to a pharmacy remotely",
      () -> AppiumBy.accessibilityId("prsc_dtl_btn_redeem")),
  ADDRESS_TITLE(
      "Title of the address field", () -> AppiumBy.accessibilityId("pha_redeem_txt_address_title")),
  ADDRESS_NAME_FIELD(
      "Name of the patient in the address field",
      () -> AppiumBy.accessibilityId("pha_redeem_address_name")),
  MISSING_PHONE_NUMBER_BANNER(
      "Missing phone number banner",
      () -> AppiumBy.accessibilityId("pha_redeem_txt_missing_phone")),
  EDIT_ADDRESS_BUTTON(
      "square and pencil button to edit the address",
      () -> AppiumBy.accessibilityId("square.and.pencil")),
  CHOOSE_PHARMACY_BUTTON(
      "Choose a pharmacy", () -> AppiumBy.accessibilityId("pha_redeem_btn_add_pharmacy"));

  private final String elementName;
  private final Supplier<By> iosLocator;

  @Override
  public Supplier<By> getAndroidLocator() {
    return () -> null;
  }
}
