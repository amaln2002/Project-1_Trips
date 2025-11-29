package com.example.proj1;

import android.app.DatePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.preference.PreferenceManager;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity5 extends AppCompatActivity {

    private static final String TRIPS_KEY = "trips_list";
    private EditText destinationField;
    private RadioGroup transportGroup;
    private EditText startDate;
    private EditText endDate;
    private EditText priceField;
    private EditText descriptionField;
    private Button btnEditTrip;
    private Button btnRemoveTrip;

    private SharedPreferences sharedPreferences;
    private Gson gson;
    private SimpleDateFormat dateFormat;
    private Calendar calendar;

    private int tripPosition;
    private String Transportation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main5);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        destinationField = findViewById(R.id.destination_field);
        transportGroup = findViewById(R.id.transport_group);
        startDate = findViewById(R.id.start_date);
        endDate = findViewById(R.id.end_date);
        priceField = findViewById(R.id.price_field);
        descriptionField = findViewById(R.id.description_field);
        btnEditTrip = findViewById(R.id.btn_edit_trip);
        btnRemoveTrip = findViewById(R.id.btn_remove_trip);

        btnEditTrip.setOnClickListener(v -> saveChanges());
        btnRemoveTrip.setOnClickListener(v -> confirmRemoveTrip());

        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        gson = new Gson();
        dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        calendar = Calendar.getInstance();

        startDate.setOnClickListener(v -> showDatePicker(startDate));
        endDate.setOnClickListener(v -> showDatePicker(endDate));

        loadTripData();
    }

    private void showDatePicker(final EditText editText) {
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(year, month, dayOfMonth);
                    editText.setText(dateFormat.format(calendar.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        datePickerDialog.show();
    }

    private void loadTripData() {
        tripPosition = getIntent().getIntExtra("position", -1);
        String destination = getIntent().getStringExtra("destination");
        Transportation = getIntent().getStringExtra("transportation");
        String start = getIntent().getStringExtra("start_date");
        String end = getIntent().getStringExtra("end_date");
        double price = getIntent().getDoubleExtra("price", 0);
        String description = getIntent().getStringExtra("description");

        if (destination != null) destinationField.setText(destination);
        if (start != null) startDate.setText(start);
        if (end != null) endDate.setText(end);
        if (price > 0) priceField.setText(String.valueOf((int) price));
        if (description != null) descriptionField.setText(description);

        if (Transportation != null) {
            if (Transportation.equals("Flight")) {
                transportGroup.check(R.id.rb_flight);
            } else if (Transportation.equals("Cruise")) {
                transportGroup.check(R.id.rb_cruise);
            } else if (Transportation.equals("Road Trip")) {
                transportGroup.check(R.id.rb_road);
            }
        }
    }

    private void saveChanges() {
        String destination = destinationField.getText().toString().trim();
        String start = startDate.getText().toString().trim();
        String end = endDate.getText().toString().trim();
        String priceStr = priceField.getText().toString().trim();
        String description = descriptionField.getText().toString().trim();

        int selectedTransportId = transportGroup.getCheckedRadioButtonId();

        if (!validateInputs(destination, start, end, priceStr, selectedTransportId)) return;

        RadioButton selectedTransport = findViewById(selectedTransportId);
        String transportation = selectedTransport.getText().toString();

        if (!validateDates(start, end)) return;

        double price = Double.parseDouble(priceStr);

        updateTrip(transportation, destination, start, end,
                transportation, price, description);

        Toast.makeText(this, "Trip updated successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void updateTrip(String transportation, String destination, String start,
                            String end, String tripType, double price, String description) {

        List<Trips> tripsList = getTripsFromPrefs();

        if (tripPosition >= 0 && tripPosition < tripsList.size()) {
            Trips updatedTrip = new Trips(
                    transportation, destination, start, end,
                    tripType, price, description
            );
            tripsList.set(tripPosition, updatedTrip);
            saveTripsToPrefs(tripsList);
        }
    }

    private void confirmRemoveTrip() {
        new AlertDialog.Builder(this)
                .setTitle("Remove Trip")
                .setMessage("Are you sure you want to remove this trip?")
                .setPositiveButton("Remove", (dialog, which) -> removeTrip())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void removeTrip() {
        List<Trips> tripsList = getTripsFromPrefs();

        if (tripPosition >= 0 && tripPosition < tripsList.size()) {
            tripsList.remove(tripPosition);
            saveTripsToPrefs(tripsList);
            Toast.makeText(this, "Trip removed successfully!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private boolean validateInputs(String destination, String start, String end,
                                   String price, int selectedTransportId) {

        if (destination.isEmpty()) {
            showAlert("Error", "Please enter a destination");
            return false;
        }

        if (selectedTransportId == -1) {
            showAlert("Error", "Please select a transportation method");
            return false;
        }

        if (start.isEmpty()) {
            showAlert("Error", "Please select a start date");
            return false;
        }

        if (end.isEmpty()) {
            showAlert("Error", "Please select an end date");
            return false;
        }

        if (price.isEmpty()) {
            showAlert("Error", "Please enter a price");
            return false;
        }

        try {
            double priceValue = Double.parseDouble(price);
            if (priceValue <= 0) {
                showAlert("Error", "Price must be greater than 0");
                return false;
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter a valid price");
            return false;
        }

        return true;
    }

    private boolean validateDates(String start, String end) {
        try {
            Date startDateObj = dateFormat.parse(start);
            Date endDateObj = dateFormat.parse(end);

            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);

            Date today = cal.getTime();

            if (startDateObj.before(today)) {
                showAlert("Error", "Start date cannot be before today");
                return false;
            }

            if (endDateObj.before(startDateObj)) {
                showAlert("Error", "End date cannot be before start date");
                return false;
            }

            return true;

        } catch (ParseException e) {
            showAlert("Error", "Invalid date format");
            return false;
        }
    }

    private List<Trips> getTripsFromPrefs() {
        String json = sharedPreferences.getString(TRIPS_KEY, null);
        Type type = new TypeToken<ArrayList<Trips>>() {}.getType();

        if (json == null) return new ArrayList<>();

        List<Trips> trips = gson.fromJson(json, type);
        return trips == null ? new ArrayList<>() : trips;
    }

    private void saveTripsToPrefs(List<Trips> trips) {
        String json = gson.toJson(trips);
        sharedPreferences.edit().putString(TRIPS_KEY, json).apply();
    }

    private void showAlert(String title, String message) {
        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}
