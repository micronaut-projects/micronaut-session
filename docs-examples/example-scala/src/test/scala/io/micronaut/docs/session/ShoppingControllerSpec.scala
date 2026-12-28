/*
 * Copyright 2017-2026 original authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.micronaut.docs.session

import io.micronaut.http.{HttpHeaders, HttpRequest}
import io.micronaut.http.client.HttpClient
import io.micronaut.http.client.annotation.Client
import io.micronaut.test.extensions.junit5.annotation.MicronautTest
import org.junit.jupiter.api.Assertions.{assertEquals, assertNotNull, assertTrue}
import org.junit.jupiter.api.Test

@MicronautTest
class ShoppingControllerSpec(@Client("/") httpClient: HttpClient):

  private val client = httpClient.toBlocking

  @Test
  def testSessionValueUsedOnReturnValue(): Unit =
    // tag::view[]
    var response = client.exchange(HttpRequest.GET[Any]("/shopping/cart"), classOf[Cart]) // <1>
    var cart = response.body

    assertNotNull(response.header(HttpHeaders.AUTHORIZATION_INFO)) // <2>
    assertNotNull(cart)
    assertTrue(cart.items.isEmpty)
    // end::view[]

    // tag::add[]
    val sessionId = response.header(HttpHeaders.AUTHORIZATION_INFO) // <1>

    response = client.exchange(HttpRequest.POST("/shopping/cart/Apple", "")
      .header(HttpHeaders.AUTHORIZATION_INFO, sessionId), classOf[Cart]) // <2>
    cart = response.body
    // end::add[]

    assertEquals(List("Apple"), cart.items)

    response = client.exchange(HttpRequest.GET[Any]("/shopping/cart")
      .header(HttpHeaders.AUTHORIZATION_INFO, sessionId), classOf[Cart])
    cart = response.body

    assertEquals(List("Apple"), cart.items)

    client.exchange(HttpRequest.POST("/shopping/cart/clear", "")
      .header(HttpHeaders.AUTHORIZATION_INFO, sessionId))
    cart = client.retrieve(HttpRequest.GET[Any]("/shopping/cart")
      .header(HttpHeaders.AUTHORIZATION_INFO, sessionId), classOf[Cart])

    assertTrue(cart.items.isEmpty)
