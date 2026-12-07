/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.matrix.avro;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import java.io.IOException;
import java.util.function.BiConsumer;

import io.matrix.avro.data.Json;
import io.matrix.avro.util.internal.Accessor;
import io.matrix.avro.util.internal.Accessor.JsonPropertiesAccessor;
import io.matrix.avro.util.internal.JacksonUtils;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.TextNode;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimaps;
import com.google.common.collect.SetMultimap;

/**
 * Base class for objects that have JSON-valued properties. Avro and JSON values
 * are represented in Java using the following mapping:
 *
 * <table>
 * <th>
 * <td>Avro type</td>
 * <td>JSON type</td>
 * <td>Java type</td></th>
 * <tr>
 * <td><code>null</code></td>
 * <td><code>null</code></td>
 * <td>{@link #NULL_VALUE}</td>
 * </tr>
 * <tr>
 * <td><code>boolean</code></td>
 * <td>Boolean</td>
 * <td><code>boolean</code></td>
 * </tr>
 * <tr>
 * <td><code>int</code></td>
 * <td>Number</td>
 * <td><code>int</code></td>
 * </tr>
 * <tr>
 * <td><code>long</code></td>
 * <td>Number</td>
 * <td><code>long</code></td>
 * </tr>
 * <tr>
 * <td><code>float</code></td>
 * <td>Number</td>
 * <td><code>float</code></td>
 * </tr>
 * <tr>
 * <td><code>double</code></td>
 * <td>Number</td>
 * <td><code>double</code></td>
 * </tr>
 * <tr>
 * <td><code>bytes</code></td>
 * <td>String</td>
 * <td><code>byte[]</code></td>
 * </tr>
 * <tr>
 * <td><code>string</code></td>
 * <td>String</td>
 * <td>{@link java.lang.String}</td>
 * </tr>
 * <tr>
 * <td><code>record</code></td>
 * <td>Object</td>
 * <td>{@link java.util.Map}</td>
 * </tr>
 * <tr>
 * <td><code>enum</code></td>
 * <td>String</td>
 * <td>{@link java.lang.String}</td>
 * </tr>
 * <tr>
 * <td><code>array</code></td>
 * <td>Array</td>
 * <td>{@link java.util.Collection}</td>
 * </tr>
 * <tr>
 * <td><code>map</code></td>
 * <td>Object</td>
 * <td>{@link java.util.Map}</td>
 * </tr>
 * <tr>
 * <td><code>fixed</code></td>
 * <td>String</td>
 * <td><code>byte[]</code></td>
 * </tr>
 * </table>
 *
 * @see Json
 */
public abstract class JsonProperties implements AvroElement {

  static {
    Accessor.setAccessor(new JsonPropertiesAccessor() {
      @Override
      protected void addProp(JsonProperties props, String name, JsonNode value) {
        props.addProp(name, value);
      }
    });
  }

  public static class Null {
    private Null() {
    }
  }

  /** A value representing a JSON <code>null</code>. */
  public static final Null NULL_VALUE = new Null();

  // use a SetMultimap for thread safety and to support multiple values per key
  // LinkedHashMultimap maintains insertion order and prevents duplicate values
  private final SetMultimap<String, JsonNode> props = Multimaps.synchronizedSetMultimap(
      LinkedHashMultimap.create()
  );

  private final Set<String> reserved;

  JsonProperties(Set<String> reserved) {
    this.reserved = reserved;
  }

  JsonProperties(Set<String> reserved, Map<String, ?> propMap) {
    this.reserved = reserved;
    for (Entry<String, ?> a : propMap.entrySet()) {
      Object v = a.getValue();
      JsonNode json;
      if (v instanceof String) {
        json = TextNode.valueOf((String) v);
      } else if (v instanceof JsonNode) {
        json = (JsonNode) v;
      } else {
        json = JacksonUtils.toJsonNode(v);
      }
      addProp(a.getKey(), json);
    }
  }

  /**
   * Returns the first value of the named, string-valued property in this schema.
   * Returns <tt>null</tt> if there is no string-valued property with that name.
   */
  public String getProp(String name) {
    Collection<JsonNode> values = props.get(name);
    if (values.isEmpty()) {
      return null;
    }
    JsonNode value = values.iterator().next();
    return value != null && value.isTextual() ? value.textValue() : null;
  }

  /**
   * Returns the first value of the named property in this schema. Returns <tt>null</tt>
   * if there is no property with that name.
   */
  private JsonNode getJsonProp(String name) {
    Collection<JsonNode> values = props.get(name);
    return values.isEmpty() ? null : values.iterator().next();
  }

  /**
   * Returns the first value of the named property in this schema. Returns <tt>null</tt>
   * if there is no property with that name.
   */
  public Object getObjectProp(String name) {
    Collection<JsonNode> values = props.get(name);
    if (values.isEmpty()) {
      return null;
    }
    return JacksonUtils.toObject(values.iterator().next());
  }

  /**
   * Returns all string values of the property named <tt>name</tt>, or an empty list if
   * there is no property with that name.
   */
  public List<String> getProps(String name) {
    return props.get(name).stream()
        .filter(JsonNode::isTextual)
        .map(JsonNode::textValue)
        .collect(Collectors.toList());
  }

  /**
   * Returns all object values of the property named <tt>name</tt>, or an empty list if
   * there is no property with that name.
   */
  public List<Object> getObjectProps(String name) {
    return props.get(name).stream()
        .map(JacksonUtils::toObject)
        .collect(Collectors.toList());
  }

  /**
   * Returns all JsonNode values of the property named <tt>name</tt>, or an empty list if
   * there is no property with that name.
   */
  public List<JsonNode> getJsonProps(String name) {
    return props.get(name).stream()
        .collect(Collectors.toList());
  }

  /**
   * Returns all properties as a map where each key maps to a list of values.
   */
  public Map<String, List<JsonNode>> getAllProps() {
    return props.asMap().entrySet().stream()
        .collect(Collectors.toMap(
            Map.Entry::getKey,
            entry -> entry.getValue().stream().collect(Collectors.toList())
        ));
  }

  public Object getObjectProp(String name, Object defaultValue) {
    Collection<JsonNode> values = props.get(name);
    if (values.isEmpty()) {
      return defaultValue;
    }
    return JacksonUtils.toObject(values.iterator().next());
  }

  /**
   * Adds a property with the given name <tt>name</tt> and value <tt>value</tt>.
   * Neither <tt>name</tt> nor <tt>value</tt> can be <tt>null</tt>. 
   * Multiple values can be added for the same property name.
   *
   * @param name  The name of the property to add
   * @param value The value for the property to add
   */
  public void addProp(String name, String value) {
    addProp(name, TextNode.valueOf(value));
  }

  public void addProp(String name, Object value) {
    if (value instanceof JsonNode) {
      addProp(name, (JsonNode) value);
    } else {
      addProp(name, JacksonUtils.toJsonNode(value));
    }
  }

  public void putAll(JsonProperties np) {
    for (String key : np.props.keySet()) {
      for (JsonNode value : np.props.get(key)) {
        addProp(key, value);
      }
    }
  }

  /**
   * Adds a property with the given name <tt>name</tt> and value <tt>value</tt>.
   * Neither <tt>name</tt> nor <tt>value</tt> can be <tt>null</tt>. 
   * Multiple values can be added for the same property name.
   *
   * @param name  The name of the property to add
   * @param value The value for the property to add
   */
  private void addProp(String name, JsonNode value) {
    if (reserved.contains(name))
      throw new AvroRuntimeException("Can't set reserved property: " + name);

    if (value == null)
      throw new AvroRuntimeException("Can't set a property to null: " + name);

    props.put(name, value);
  }

  /**
   * Adds all the props from the specified json properties.
   *
   * @see #getObjectProps()
   */
  public void addAllProps(JsonProperties properties) {
    for (String key : properties.props.keySet()) {
      for (JsonNode value : properties.props.get(key)) {
        addProp(key, value);
      }
    }
  }

  /** Return the defined properties as an unmodifiable Map. */
  public Map<String, Object> getObjectProps() {
    Map<String, Object> result = new LinkedHashMap<>();
    for (String key : props.keySet()) {
      Collection<JsonNode> values = props.get(key);
      if (!values.isEmpty()) {
        result.put(key, JacksonUtils.toObject(values.iterator().next()));
      }
    }
    return Collections.unmodifiableMap(result);
  }

  public boolean propsContainsKey(String key) {
    return this.props.containsKey(key);
  }

  public void forEachProperty(BiConsumer<String, Object> consumer) {
    for (String key : props.keySet()) {
      Collection<JsonNode> values = props.get(key);
      if (!values.isEmpty()) {
        // For backward compatibility, only pass the first value
        consumer.accept(key, JacksonUtils.toObject(values.iterator().next()));
      }
    }
  }

  void writeProps(JsonGenerator gen) throws IOException {
    // Write properties maintaining insertion order
    for (String key : props.keySet()) {
      Collection<JsonNode> values = props.get(key);
      if (values.size() == 1) {
        // Single value - write as before for backward compatibility
        gen.writeFieldName(key);
        gen.writeTree(values.iterator().next());
      } else if (values.size() > 1) {
        // Multiple values - write as array
        gen.writeFieldName(key);
        gen.writeStartArray();
        for (JsonNode value : values) {
          gen.writeTree(value);
        }
        gen.writeEndArray();
      }
    }
  }

  int propsHashCode() {
    return props.hashCode();
  }

  boolean propsEqual(JsonProperties np) {
    return Objects.equals(props, np.props);
  }

  /**
   * Returns true if any properties are present, false otherwise.
   */
  public boolean hasProps() {
    return !props.isEmpty();
  }

  /**
   * Returns true if a property with the given name <tt>name</tt> is present,
   * false otherwise.
   */
  public boolean hasProp(String name) {
    return props.containsKey(name);
  }

}
