package com.receparslan.finance.model;

import com.google.gson.annotations.SerializedName;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Equity {

    // Nested classes for JSON parsing
    @SerializedName("chart")
    private final Chart chart = new Chart();

    // Check if the response contains the data needed to display the equity
    @SuppressWarnings("ConstantValue")
    public boolean isValid() {
        return chart != null
                && chart.results != null
                && chart.results.length > 0
                && chart.results[0] != null
                && chart.results[0].meta != null
                && chart.results[0].meta.symbol != null;
    }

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
        return isOpenAt(System.currentTimeMillis() / 1000);
    }

    // Check if the given time in seconds is within the regular trading session
    boolean isOpenAt(long now) {
        CurrentTradingPeriod period = chart.results[0].meta.currentTradingPeriod;
        return period != null
                && period.regular != null
                && now >= period.regular.start
                && now < period.regular.end;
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

        @SerializedName("currentTradingPeriod")
        private CurrentTradingPeriod currentTradingPeriod; // Trading sessions of the day
    }

    // Nested classes for JSON parsing
    private static class CurrentTradingPeriod {
        @SerializedName("regular")
        private TradingPeriod regular; // Regular trading session
    }

    // Nested classes for JSON parsing
    @SuppressWarnings("unused")
    private static class TradingPeriod {
        @SerializedName("start")
        private long start; // Session start in seconds

        @SerializedName("end")
        private long end; // Session end in seconds
    }
}
