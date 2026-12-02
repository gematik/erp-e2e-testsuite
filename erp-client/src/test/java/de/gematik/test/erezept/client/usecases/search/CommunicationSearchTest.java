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

package de.gematik.test.erezept.client.usecases.search;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.gematik.bbriccs.utils.PrivateConstructorsUtil;
import de.gematik.test.erezept.client.rest.param.IQueryParameter;
import de.gematik.test.erezept.client.rest.param.QueryParameter;
import lombok.val;
import org.junit.jupiter.api.Test;

class CommunicationSearchTest {

  @Test
  void shouldNotInstantiate() {
    assertTrue(PrivateConstructorsUtil.isUtilityConstructor(CommunicationSearch.class));
  }

  @Test
  void getNewCommunications() {
    val cmd = CommunicationSearch.getNewCommunications();
    assertTrue(cmd.getRequestLocator().contains("?received=NULL"));
  }

  @Test
  void getLatestCommunicationsTest() {
    val cmd = CommunicationSearch.getLatestCommunications();
    assertTrue(cmd.getRequestLocator().contains("_sort=-sent"));
  }

  @Test
  void getLatestNewCommunicationsTest() {
    val cmd = CommunicationSearch.getLatestNewCommunications();
    assertTrue(cmd.getRequestLocator().contains("_sort=-sent"));
    assertTrue(cmd.getRequestLocator().contains("?received=NULL"));
  }

  @Test
  void getRecipientCommunicationShouldWork() {
    val cmd = CommunicationSearch.getRecipientCommunications("TestId");
    assertTrue(cmd.getRequestLocator().contains("TestId"));
    assertTrue(cmd.getRequestLocator().contains("recipient"));
  }

  @Test
  void getSenderCommunicationShouldWork() {
    val cmd = CommunicationSearch.getSenderCommunications("TestId");
    assertTrue(cmd.getRequestLocator().contains("TestId"));
    assertTrue(cmd.getRequestLocator().contains("sender"));
  }

  @Test
  void withAdditionalQueryShouldWorkWithoutParam() {
    val cmd =
        CommunicationSearch.withAdditionalQuery(
            IQueryParameter.search().hasSender("id").createParameter());
    assertTrue(cmd.getRequestLocator().contains("id"));
    assertTrue(cmd.getRequestLocator().contains("sender"));
  }

  @Test
  void shouldCreatePagingQueryProperly() {
    val cmd = CommunicationSearch.searchFor().paging(2, 10).unsorted();

    val locator = cmd.getRequestLocator();

    assertTrue(locator.startsWith("/Communication?"), locator);
    assertTrue(locator.contains("__offset=2"), locator);
    assertTrue(locator.contains("_count=10"), locator);

    // make sure that exactly 2 parameters are set
    assertEquals(2, locator.substring(locator.indexOf('?') + 1).split("&").length, locator);
  }

  @Test
  void shouldCreateSearchWithCustomQuery() {
    val cmd =
        CommunicationSearch.searchFor()
            .customParameter("custom", "value")
            .customParameter("another", "value2")
            .unsorted();

    val locator = cmd.getRequestLocator();

    assertTrue(locator.startsWith("/Communication?"), locator);
    assertTrue(locator.contains("custom=value"), locator);
    assertTrue(locator.contains("another=value2"), locator);

    // make sure that exactly 2 parameters are set
    assertEquals(2, locator.substring(locator.indexOf('?') + 1).split("&").length, locator);
  }

  @Test
  void shouldCreateSearchWithCustomQuery02() {
    val cmd =
        CommunicationSearch.searchFor()
            .customParameter(
                new QueryParameter("custom", "value"), new QueryParameter("another", "value2"))
            .unsorted();

    val locator = cmd.getRequestLocator();

    assertTrue(locator.startsWith("/Communication?"), locator);
    assertTrue(locator.contains("custom=value"), locator);
    assertTrue(locator.contains("another=value2"), locator);

    // make sure that exactly 2 parameters are set
    assertEquals(2, locator.substring(locator.indexOf('?') + 1).split("&").length, locator);
  }
}
