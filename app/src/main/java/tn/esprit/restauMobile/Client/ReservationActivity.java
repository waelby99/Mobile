package tn.esprit.restauMobile.Client;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import tn.esprit.restauMobile.MainActivity;
import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.entities.Reservation;
import tn.esprit.restauMobile.daos.ReservationDAO;

public class ReservationActivity extends Activity {
    RecyclerView recyclerView;
    List<Reservation> reservationList;
    Button navProfile, navSignOut;
    TextView clientNameTextView;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservation);

        // Set up shared preferences
        sharedPreferences = getSharedPreferences("LoginPreferences", MODE_PRIVATE);
        String clientName = sharedPreferences.getString("username", "Client");

        // Set the client name in the text view
        clientNameTextView = findViewById(R.id.clientName);
        clientNameTextView.setText("Mes Résèrvations");

        // Initialize the RecyclerView
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetch reservations from the database
        AppDataBase db = AppDataBase.getAppDataBase(getApplicationContext());
        ReservationDAO reservationDAO = db.reservationDAO();
        reservationList = reservationDAO.getReservationsByUserId(sharedPreferences.getInt("id", -1));

        // Set up the adapter
        ReservationAdapter reservationAdapter = new ReservationAdapter(reservationList, this);
        recyclerView.setAdapter(reservationAdapter);

        // Set up navigation buttons
        navProfile = findViewById(R.id.nav_profile);
        navSignOut = findViewById(R.id.nav_signout);

        navProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ReservationActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        navSignOut.setOnClickListener(v -> signOut());
    }

    private void signOut() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(ReservationActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
