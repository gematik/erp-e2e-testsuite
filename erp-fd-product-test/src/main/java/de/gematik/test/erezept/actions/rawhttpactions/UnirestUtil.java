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

package de.gematik.test.erezept.actions.rawhttpactions;

import kong.unirest.core.HttpResponse;
import lombok.experimental.UtilityClass;
import lombok.val;

@UtilityClass
public class UnirestUtil {

  /*
   * renders the response in the raw wire format defined by RFC 9112
   * TODO: why do we use unirest at all? Using HttpBClient would allow us to re-use this functionality and avoid the dependency on unirest.
   */
  public static String serializeResponse(HttpResponse<?> response) {
    val sb = new StringBuilder();
    sb.append("HTTP/1.1 ")
        .append(response.getStatus())
        .append(' ')
        .append(response.getStatusText())
        .append("\r\n");

    response
        .getHeaders()
        .all()
        .forEach(h -> sb.append(h.getName()).append(": ").append(h.getValue()).append("\r\n"));

    sb.append("\r\n");

    val body = response.getBody();
    if (body != null) {
      sb.append(body);
    }
    return sb.toString();
  }
}
