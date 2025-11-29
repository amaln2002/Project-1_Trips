package com.example.proj1;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.preference.PreferenceManager;
import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class MainActivity2 extends AppCompatActivity {

    private static final String TRIPS_KEY = "trips_list";
    private RecyclerView recyclerView;
    private TripAdapter tripAdapter;
    private List<Trips> TripsList;
    private List<Trips> displayedTripsList;
    private EditText searchTripsEdt;
    private MaterialButton searchButton;

    private SharedPreferences sharedPreferences;
    private Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        searchTripsEdt = findViewById(R.id.search_trips);
        searchButton = findViewById(R.id.btn_search);

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);
        gson = new Gson();

        setupRecyclerView();
        setupSearch();
        loadTrips();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTrips();
    }

    private void setupRecyclerView() {
        recyclerView = findViewById(R.id.recycler_view_trips);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        TripsList = new ArrayList<>();
        displayedTripsList = new ArrayList<>();

        tripAdapter = new TripAdapter(displayedTripsList, new TripAdapter.OnItemClickListener() {
            @Override
            public void onEditClick(Trips trip, int position) {
                Intent intent = new Intent(MainActivity2.this, MainActivity5.class);
                intent.putExtra("position", position);
                intent.putExtra("destination", trip.getDestination());
                intent.putExtra("transportation", trip.getTransportation());
                intent.putExtra("start_date", trip.getStartDate());
                intent.putExtra("end_date", trip.getEndDate());
                intent.putExtra("price", trip.getPrice());
                intent.putExtra("trip_type", trip.getTripType());
                intent.putExtra("description", trip.getDescription());
                startActivity(intent);
            }
        });

        recyclerView.setAdapter(tripAdapter);
    }

    private void setupSearch() {
        searchButton.setOnClickListener(v -> {
            String query = searchTripsEdt.getText().toString().trim().toLowerCase();

            if (query.isEmpty()) {
                tripAdapter.updateTrips(new ArrayList<>(TripsList));
                return;
            }

            List<Trips> filteredList = new ArrayList<>();
            for (Trips trip : TripsList) {
                if (trip.getDestination().toLowerCase().contains(query)) {
                    filteredList.add(trip);
                }
            }

            tripAdapter.updateTrips(filteredList);
        });
    }

    private void loadTrips() {
        String json = sharedPreferences.getString(TRIPS_KEY, null);
        Type type = new TypeToken<ArrayList<Trips>>() {}.getType();

        if (json != null) {
            TripsList = gson.fromJson(json, type);
            if (TripsList == null) {
                TripsList = new ArrayList<>();
            }
        } else {
            TripsList = new ArrayList<>();
        }

        tripAdapter.updateTrips(new ArrayList<>(TripsList));
    }
}
