package fr.univ.covoiturage.web;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import fr.univ.covoiturage.TestSupport.FakeHttpExchange;
import org.junit.jupiter.api.Test;

class CsrfTokensTest {
    @Test
    void generatedTokenIsValid() {
        FakeHttpExchange exchange = new FakeHttpExchange();
        String token = CsrfTokens.get(exchange.request());
        exchange.parameter(CsrfTokens.PARAMETER_NAME, token);

        assertTrue(CsrfTokens.isValid(exchange.request()));
    }

    @Test
    void missingSessionOrTokenIsRejected() {
        FakeHttpExchange exchange = new FakeHttpExchange();

        assertFalse(CsrfTokens.isValid(exchange.request()));

        CsrfTokens.get(exchange.request());

        assertFalse(CsrfTokens.isValid(exchange.request()));
    }

    @Test
    void wrongTokenIsRejected() {
        FakeHttpExchange exchange = new FakeHttpExchange();
        CsrfTokens.get(exchange.request());
        exchange.parameter(CsrfTokens.PARAMETER_NAME, "wrong-token");

        assertFalse(CsrfTokens.isValid(exchange.request()));
    }

    @Test
    void rotateReplacesPreviousToken() {
        FakeHttpExchange exchange = new FakeHttpExchange();
        String oldToken = CsrfTokens.get(exchange.request());

        CsrfTokens.rotate(exchange.request());
        String newToken = CsrfTokens.get(exchange.request());

        assertNotEquals(oldToken, newToken);

        exchange.parameter(CsrfTokens.PARAMETER_NAME, oldToken);
        assertFalse(CsrfTokens.isValid(exchange.request()));

        exchange.parameter(CsrfTokens.PARAMETER_NAME, newToken);
        assertTrue(CsrfTokens.isValid(exchange.request()));
    }
}
