package com.receparslan.finance.service;

import com.receparslan.finance.model.Equity;

import io.reactivex.rxjava3.core.Observable;
import retrofit2.http.GET;
import retrofit2.http.Path;

public interface YahooFinanceAPI {

    // Get equity data from Yahoo Finance API
    @GET("/v8/finance/chart/{symbol}")
    Observable<Equity> getEquity(@Path("symbol") String symbol);
}
