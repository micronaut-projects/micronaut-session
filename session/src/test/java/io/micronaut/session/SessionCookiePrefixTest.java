package io.micronaut.session;

import io.micronaut.context.annotation.Property;
import io.micronaut.context.annotation.Requires;
import io.micronaut.http.HttpRequest;
import io.micronaut.http.HttpResponse;
import io.micronaut.http.HttpStatus;
import io.micronaut.http.annotation.Controller;
import io.micronaut.http.annotation.Get;
import io.micronaut.http.client.BlockingHttpClient;
import io.micronaut.http.client.HttpClient;
import io.micronaut.http.client.annotation.Client;
import io.micronaut.http.cookie.Cookie;
import io.micronaut.test.extensions.junit5.annotation.MicronautTest;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Property(name = "spec.name", value = "SessionCookiePrefixTest")
@Property(name = "micronaut.session.http.prefix", value = "foo-")
@MicronautTest
class SessionCookiePrefixTest {

    @Test
    void sessionIsFoundWhenTheCookieHasThePrefix(@Client("/") HttpClient httpClient) {
        BlockingHttpClient client = httpClient.toBlocking();
        HttpResponse<String> first = client.exchange(HttpRequest.GET("/counter"), String.class);
        assertEquals("1", first.body());
        String cookieValue = sessionCookie(first);
        assertTrue(decode(cookieValue).startsWith("foo-"));

        HttpResponse<String> second = client.exchange(HttpRequest.GET("/counter").cookie(Cookie.of("SESSION", cookieValue)), String.class);
        assertEquals("2", second.body());
    }

    @Test
    void cookieShorterThanThePrefixStartsANewSession(@Client("/") HttpClient httpClient) {
        HttpResponse<String> response = httpClient.toBlocking()
            .exchange(HttpRequest.GET("/counter").cookie(Cookie.of("SESSION", encode("ab"))), String.class);
        assertEquals(HttpStatus.OK, response.status());
        assertEquals("1", response.body());
    }

    @Test
    void cookieWithoutThePrefixIsStillAccepted(@Client("/") HttpClient httpClient) {
        // a session created before the prefix was configured keeps working
        BlockingHttpClient client = httpClient.toBlocking();
        String id = decode(sessionCookie(client.exchange(HttpRequest.GET("/counter"), String.class))).substring("foo-".length());

        HttpResponse<String> response = client.exchange(HttpRequest.GET("/counter").cookie(Cookie.of("SESSION", encode(id))), String.class);
        assertEquals("2", response.body());
    }

    private static String sessionCookie(HttpResponse<?> response) {
        return response.getCookie("SESSION").orElseThrow().getValue();
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    @Requires(property = "spec.name", value = "SessionCookiePrefixTest")
    @Controller("/counter")
    static class CounterController {

        @Get
        String count(Session session) {
            int count = session.get("count", Integer.class).orElse(0) + 1;
            session.put("count", count);
            return String.valueOf(count);
        }
    }
}
