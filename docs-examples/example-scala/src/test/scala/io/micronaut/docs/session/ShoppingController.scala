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

// tag::imports[]
import io.micronaut.http.annotation.{Controller, Get, Post}
import io.micronaut.session.Session
import io.micronaut.session.annotation.SessionValue
import org.jspecify.annotations.Nullable
// end::imports[]

// tag::class[]
object ShoppingController:
  private final val AttrCart = "cart" // <1>

@Controller("/shopping")
class ShoppingController:
  import ShoppingController.AttrCart
// end::class[]

  // tag::view[]
  @Get("/cart")
  @SessionValue(AttrCart) // <1>
  def viewCart(@SessionValue @Nullable cart: Cart): Cart = // <2>
    Option(cart).getOrElse(Cart())
  // end::view[]

  // tag::add[]
  @Post("/cart/{name}")
  def addItem(session: Session, name: String): Cart = // <2>
    val cart = session.get(AttrCart, classOf[Cart]).orElseGet { () => // <3>
      val newCart = Cart()
      session.put(AttrCart, newCart) // <4>
      newCart
    }
    cart.items = cart.items :+ name
    cart
  // end::add[]

  // tag::clear[]
  @Post("/cart/clear")
  def clearCart(@Nullable session: Session): Unit =
    Option(session).foreach(_.remove(AttrCart))
  // end::clear[]

// tag::endclass[]
// end::endclass[]
