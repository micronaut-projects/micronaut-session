import { HttpHeaders, HttpRequest } from "java:io.micronaut.http";
import { HttpClient } from "java:io.micronaut.http.client";
import { Client } from "java:io.micronaut.http.client.annotation";
import { MicronautTest } from "java:io.micronaut.test.extensions.junit5.annotation";
import { Inject } from "java:jakarta.inject";
import { Assertions, Test } from "java:org.junit.jupiter.api";
import { Cart } from "./Cart";

@MicronautTest
export class ShoppingControllerSpec {

    @Inject
    @Client("/")
    private client!: HttpClient;

    @Test
    async sessionValueUsedOnReturnValue(): Promise<void> {
        // tag::view[]
        let response = await this.client.exchange(HttpRequest.GET("/shopping/cart"), Cart); // <1>
        let cart = response!.body();

        Assertions.assertNotNull(response!.header(HttpHeaders.AUTHORIZATION_INFO)); // <2>
        Assertions.assertEquals(0, cart?.items.length);
        // end::view[]

        // tag::add[]
        const sessionId = response!.header(HttpHeaders.AUTHORIZATION_INFO)!; // <1>

        response = await this.client.exchange(HttpRequest.POST("/shopping/cart/Apple", "")
            .header(HttpHeaders.AUTHORIZATION_INFO, sessionId), Cart); // <2>
        cart = response!.body();
        // end::add[]

        Assertions.assertEquals("Apple", cart?.items.join());

        await this.client.exchange(HttpRequest.POST("/shopping/cart/Pear", "")
            .header(HttpHeaders.AUTHORIZATION_INFO, sessionId), Cart);
        Assertions.assertEquals("Apple,Pear", await this.itemsOf(sessionId));

        await this.client.exchange(HttpRequest.POST("/shopping/cart/clear", "")
            .header(HttpHeaders.AUTHORIZATION_INFO, sessionId));
        Assertions.assertEquals("", await this.itemsOf(sessionId));
    }

    private async itemsOf(sessionId: string): Promise<string | undefined> {
        const response = await this.client.exchange(HttpRequest.GET("/shopping/cart")
            .header(HttpHeaders.AUTHORIZATION_INFO, sessionId), Cart);
        return response!.body()?.items.join();
    }
}
