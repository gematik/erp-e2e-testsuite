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

import kong.unirest.core.GenericType;
import kong.unirest.core.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * This class is required to force unirest to use jackson 3 instead of jackson 2. The default
 * jackson object mapper is using jackson 2 and this causes problems when using jackson 3 in the
 * project. This class implements the unirest ObjectMapper
 */
public class Jackson3ObjectMapper implements ObjectMapper {

  private final JsonMapper mapper;

  public Jackson3ObjectMapper() {
    this(JsonMapper.builder().build());
  }

  public Jackson3ObjectMapper(JsonMapper mapper) {
    this.mapper = mapper;
  }

  @Override
  public <T> T readValue(String value, Class<T> valueType) {
    return mapper.readValue(value, valueType);
  }

  @Override
  public <T> T readValue(String value, GenericType<T> genericType) {
    return mapper.readValue(value, mapper.constructType(genericType.getType()));
  }

  @Override
  public String writeValue(Object value) {
    return mapper.writeValueAsString(value);
  }
}
