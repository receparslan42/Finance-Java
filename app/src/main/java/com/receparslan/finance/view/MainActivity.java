package com.receparslan.finance.view;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.opencsv.CSVReader;
import com.receparslan.finance.R;
import com.receparslan.finance.adapter.RecyclerAdapter;
import com.receparslan.finance.databinding.ActivityMainBinding;
import com.receparslan.finance.model.Equity;
import com.receparslan.finance.service.YahooFinanceAPI;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    // Base URL for Yahoo Finance API
    final String BASE_URL = "https://query1.finance.yahoo.com";

    // ArrayList for Equity objects
    final ArrayList<Equity> equityArrayList = new ArrayList<>();

    // ArrayList for company symbols
    ArrayList<String> symbolArrayList;

    // YahooFinanceAPI object for API requests
    YahooFinanceAPI yahooFinanceAPI;

    // Retrofit object for API requests
    Retrofit retrofit;

    // RecyclerView object for displaying equities
    RecyclerView recyclerView;

    // ViewBinding object
    ActivityMainBinding binding;

    // CompositeDisposable object for RxJava
    CompositeDisposable compositeDisposable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        // ViewBinding initialization
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Set padding for system bars
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        compositeDisposable = new CompositeDisposable(); // Initialize CompositeDisposable

        checkConnection(); // Check internet connection every 3 seconds

        // Reload button click listener for refreshing data
        binding.reloadButton.setOnClickListener(v -> setData());

        // RecyclerView initialization
        recyclerView = binding.recyclerView;
        recyclerView.setAdapter(new RecyclerAdapter(equityArrayList));
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Retrofit initialization for API requests
        retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                .addConverterFactory(GsonConverterFactory.create()).build();

        // YahooFinanceAPI initialization
        yahooFinanceAPI = retrofit.create(YahooFinanceAPI.class);

        // Get company symbols from CSV file
        try (CSVReader csvReader = new CSVReader(new BufferedReader(new InputStreamReader(getAssets().open("Symbols.csv"))))) {
            List<String[]> symbols = csvReader.readAll();

            symbolArrayList = new ArrayList<>();
            for (String[] symbol : symbols)
                symbolArrayList.add(symbol[0]);

            Collections.sort(symbolArrayList); // Sort symbols alphabetically
        } catch (Exception e) {
            Log.e("File Not Found!", "Company files not found.");
        }

        setData(); // Set data for the first time
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        compositeDisposable.clear();
    }

    // Set data for RecyclerView from API
    private void setData() {
        // Clear previous subscriptions
        if (compositeDisposable != null)
            compositeDisposable.clear();
        else
            compositeDisposable = new CompositeDisposable();

        // Clear previous data in equityArrayList and notify adapter
        int previousSize = equityArrayList.size();
        if (previousSize > 0) {
            equityArrayList.clear();
            Objects.requireNonNull(recyclerView.getAdapter()).notifyItemRangeRemoved(0, previousSize);
        }

        // Get data for each company symbol from API
        for (String symbol : symbolArrayList) {
            compositeDisposable.add(yahooFinanceAPI.getEquity(symbol)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(result -> {
                        equityArrayList.add(result);
                        equityArrayList.sort(Comparator.comparing(Equity::getSymbol));

                        // Notify adapter about the new item inserted
                        int insertedIndex = equityArrayList.indexOf(result);
                        Objects.requireNonNull(recyclerView.getAdapter()).notifyItemInserted(insertedIndex);
                    }, throwable -> Log.e("Error Because of API", "getEquity failed for " + symbol, throwable)));
        }
    }

    // Method to check the internet connection
    private void checkConnection() {
        Handler handler = new Handler(Looper.getMainLooper());
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                ConnectivityManager connectivityManager = (ConnectivityManager) binding.getRoot().getContext().getSystemService(Context.CONNECTIVITY_SERVICE);
                NetworkCapabilities capabilities = connectivityManager.getNetworkCapabilities(connectivityManager.getActiveNetwork());

                if (capabilities == null || !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
                    builder.setTitle("No Internet Connection");
                    builder.setMessage("Please check your internet connection and try again.");
                    builder.setPositiveButton("OK", (dialogInterface, i) -> {
                        dialogInterface.dismiss();
                        finish();
                    });
                    if (!isFinishing())
                        builder.show();
                }
                handler.postDelayed(this, 3000);
            }
        };
        handler.post(runnable);
    }
}