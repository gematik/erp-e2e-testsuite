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

import de.gematik.test.erezept.client.rest.param.IQueryParameter;
import de.gematik.test.erezept.client.rest.param.QueryParameter;
import de.gematik.test.erezept.client.rest.param.SortOrder;
import de.gematik.test.erezept.client.rest.param.SortParameter;
import de.gematik.test.erezept.client.usecases.CommunicationGetCommand;
import java.util.LinkedList;
import java.util.List;
import lombok.val;

public class CommunicationSearch {

  private CommunicationSearch() {
    throw new AssertionError();
  }

  public static Builder searchFor() {
    return new Builder();
  }

  public static CommunicationGetCommand getNewCommunications() {
    return searchFor().nonReceived().unsorted();
  }

  public static CommunicationGetCommand getNewCommunications(SortOrder order) {
    return searchFor().nonReceived().sortedBySendDate(order);
  }

  public static CommunicationGetCommand getRecipientCommunications(String id) {
    return searchFor().recipient(id).unsorted();
  }

  public static CommunicationGetCommand withAdditionalQuery(List<IQueryParameter> queryParameter) {
    return searchFor().specificQuery(queryParameter).unsorted();
  }

  public static CommunicationGetCommand getSenderCommunications(String id) {
    return searchFor().sender(id).unsorted();
  }

  public static CommunicationGetCommand getLatestCommunications() {
    return getAllCommunications(SortOrder.DESCENDING);
  }

  public static CommunicationGetCommand getLatestNewCommunications() {
    return getNewCommunications(SortOrder.DESCENDING);
  }

  public static CommunicationGetCommand getAllCommunications(SortOrder order) {
    return searchFor().sortedBySendDate(order);
  }

  public static class Builder {
    private final List<IQueryParameter> searchParams = new LinkedList<>();

    public Builder customParameter(String key, String value) {
      searchParams.add(new QueryParameter(key, value));
      return this;
    }

    public Builder customParameter(IQueryParameter... param) {
      searchParams.addAll(List.of(param));
      return this;
    }

    public Builder specificQuery(List<IQueryParameter> queryParameter) {
      searchParams.addAll(queryParameter);
      return this;
    }

    public Builder nonReceived() {
      searchParams.add(new QueryParameter("received", "NULL"));
      return this;
    }

    public Builder recipient(String id) {
      searchParams.add(new QueryParameter("recipient", id));
      return this;
    }

    public Builder sender(String id) {
      searchParams.add(new QueryParameter("sender", id));
      return this;
    }

    /**
     * Adds a paging offset to the search, sent as the {@code __offset} query parameter. The
     * E-Rezept FD will skip the given number of matching Communication resources before returning
     * results, which allows paging through a large result set in combination with {@link
     * #count(int)}. An offset of {@code 0} starts at the first matching resource.
     *
     * @param offset the number of matching Communication resources to skip; must not be negative
     * @return this builder for further configuration
     */
    public Builder offset(int offset) {
      val offsetParam = IQueryParameter.search().withOffset(offset).createParameter().getFirst();
      searchParams.add(offsetParam);
      return this;
    }

    /**
     * Adds a paging count to the search, sent as the {@code __count} query parameter. The E-Rezept
     * FD will return at most this number of matching Communication resources, which allows paging
     * through a large result set in combination with {@link #offset(int)}.
     *
     * @param count the maximum number of matching Communication resources to return; must be
     *     positive
     * @return this builder for further configuration
     */
    public Builder count(int count) {
      val countParam = IQueryParameter.search().withCount(count).createParameter().getFirst();
      searchParams.add(countParam);
      return this;
    }

    /**
     * Adds both a paging offset and count to the search, sent as the {@code __offset} and {@code
     * __count} query parameters. The E-Rezept FD will skip the given number of matching
     * Communication resources before returning results, and will return at most the given number of
     * matching Communication resources, which allows paging through a large result set.
     *
     * @param offset the number of matching Communication resources to skip; must not be negative
     * @param count the maximum number of matching Communication resources to return; must be
     *     positive
     * @return this builder for further configuration
     */
    public Builder paging(int offset, int count) {
      return this.offset(offset).count(count);
    }

    public CommunicationGetCommand unsorted() {
      return new CommunicationGetCommand(searchParams);
    }

    public CommunicationGetCommand sortedBySendDate(SortOrder order) {
      searchParams.add(new SortParameter("sent", order));
      return unsorted();
    }
  }
}
