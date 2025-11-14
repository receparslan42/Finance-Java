package com.receparslan.finance.model;

import com.google.gson.annotations.SerializedName;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Equity {

    // Nested classes for JSON parsing
    @SerializedName("chart")
    private final Chart chart = new Chart();

    // Get the symbol of the equity
    public String getSymbol() {
        return chart.results[0].meta.symbol;
    }

    // Get the long name of the equity
    public String getLongName() {
        return chart.results[0].meta.longName;
    }

    // Get the short name of the equity
    public String getShortName() {
        return chart.results[0].meta.shortName;
    }

    // Get the price of the equity
    public double getPrice() {
        return chart.results[0].meta.price;
    }

    // Convert the time to a readable format and return it
    public String getTime() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(" dd.MM.yyyy \n      HH:mm", Locale.getDefault());
        return simpleDateFormat.format(new Date(chart.results[0].meta.time * 1000));
    }

    // Check if the market is open
    public boolean isOpen() {
        return chart.results[0].meta.isOpen;
    }

    // Nested classes for JSON parsing
    private static class Chart {
        @SerializedName("result")
        private final Result[] results = new Result[1];
    }

    // Nested classes for JSON parsing
    private static class Result {
        @SerializedName("meta")
        private final Meta meta = new Meta();
    }

    // Nested classes for JSON parsing
    private static class Meta {
        @SerializedName("symbol")
        private String symbol; // Symbol of the equity

        @SerializedName("longName")
        private String longName; // Long name of the equity

        @SerializedName("shortName")
        private String shortName; // Short name of the equity

        @SerializedName("regularMarketPrice")
        private double price; // Price of the equity

        @SerializedName("regularMarketTime")
        private long time; // Time in seconds

        @SerializedName("hasPrePostMarketData")
        private boolean isOpen; // Check if the market is open
    }
}
