// tag::imports[]
import { Controller, Get, Post } from "java:io.micronaut.http.annotation";
import { Session } from "java:io.micronaut.session";
import { SessionValue } from "java:io.micronaut.session.annotation";
import { Cart } from "./Cart";
// end::imports[]

// tag::class[]
const ATTR_CART = "cart"; // <1>

@Controller("/shopping")
export class ShoppingController {
// end::class[]

    // tag::view[]
    @Get("/cart")
    @SessionValue(ATTR_CART) // <1>
    viewCart(@SessionValue cart: Cart | null): Cart { // <2>
        return cart ?? new Cart();
    }
    // end::view[]

    // tag::add[]
    @Post("/cart/{name}")
    addItem(session: Session, name: string): Cart { // <2>
        const cart = session.get(ATTR_CART, Cart).orElse(null); // <3>
        const updated = new Cart([...cart?.items ?? [], name]);
        session.put(ATTR_CART, updated); // <4>
        return updated;
    }
    // end::add[]

    // tag::clear[]
    @Post("/cart/clear")
    clearCart(session: Session | null): void {
        session?.remove(ATTR_CART);
    }
    // end::clear[]

// tag::endclass[]
}
// end::endclass[]
