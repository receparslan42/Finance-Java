package com.receparslan.finance.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.google.gson.Gson;

import org.junit.Test;

public class EquityTest {

    private static final long START = 1798180200L;
    private static final long END = 1798210800L;

    private static Equity parse(String json) {
        return new Gson().fromJson(json, Equity.class);
    }

    // Same structure as a real response, where hasPrePostMarketData is false even during the session
    private static Equity equityWithSession() {
        return parse("{\"chart\":{\"result\":[{\"meta\":{\"symbol\":\"THYAO.IS\",\"regularMarketPrice\":337.25,"
                + "\"hasPrePostMarketData\":false,\"currentTradingPeriod\":{\"regular\":{\"start\":" + START
                + ",\"end\":" + END + "}}}}],\"error\":null}}");
    }

    @Test
    public void validResponse_isParsed() {
        Equity equity = equityWithSession();

        assertTrue(equity.isValid());
        assertEquals("THYAO.IS", equity.getSymbol());
        assertEquals(337.25, equity.getPrice(), 0.0);
    }

    @Test
    public void market_isOpenOnlyDuringRegularSession() {
        Equity equity = equityWithSession();

        assertFalse(equity.isOpenAt(START - 1));
        assertTrue(equity.isOpenAt(START));
        assertTrue(equity.isOpenAt(END - 1));
        assertFalse(equity.isOpenAt(END));
    }

    @Test
    public void market_isClosedWhenSessionIsMissing() {
        assertFalse(parse("{\"chart\":{\"result\":[{\"meta\":{\"symbol\":\"THYAO.IS\"}}]}}").isOpenAt(START));
        assertFalse(parse("{\"chart\":{\"result\":[{\"meta\":{\"symbol\":\"THYAO.IS\",\"currentTradingPeriod\":{}}}]}}").isOpenAt(START));
    }

    @Test
    public void emptyResponses_areInvalid() {
        String[] responses = {
                "{}",
                "{\"chart\":null}",
                "{\"chart\":{}}",
                "{\"chart\":{\"result\":null}}",
                "{\"chart\":{\"result\":[]}}",
                "{\"chart\":{\"result\":[null]}}",
                "{\"chart\":{\"result\":[{\"meta\":null}]}}",
                "{\"chart\":{\"result\":[{\"meta\":{}}]}}"
        };

        for (String response : responses)
            assertFalse(response, parse(response).isValid());
    }
}
