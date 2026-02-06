package tn.esprit.restauMobile.Restaurant.Restau;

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

import java.util.ArrayList;
import java.util.List;

import tn.esprit.restauMobile.Client.ProfileActivity;
import tn.esprit.restauMobile.MainActivity;
import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.entities.Reservation;
import tn.esprit.restauMobile.entities.Restaurant;
import tn.esprit.restauMobile.entities.User;
import tn.esprit.restauMobile.daos.ReservationDAO;
import tn.esprit.restauMobile.daos.RestaurantDAO;
import tn.esprit.restauMobile.daos.UserDAO;

public class ReservationsOnMyRestaurantsActivity extends Activity {
    RecyclerView recyclerView;
    List<User> userList;
    List<Reservation> reservations;
    List<Restaurant> restaurants;
    Button navProfile, navSignOut;
    TextView clientNameTextView;
    SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservations_on_my_restaurants);

        // Set up shared preferences
        sharedPreferences = getSharedPreferences("LoginPreferences", MODE_PRIVATE);
        String clientName = sharedPreferences.getString("username", "Client");

        // Set the client name in the text view
        clientNameTextView = findViewById(R.id.clientName);
        clientNameTextView.setText("Utilisateurs ayant réservé sur mes restaurants");

        // Initialize the RecyclerView
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Fetch the user's restaurants
        AppDataBase db = AppDataBase.getAppDataBase(getApplicationContext());
        RestaurantDAO restaurantDAO = db.restaurantDAO();
        restaurants = restaurantDAO.getRestaurantByUserId(sharedPreferences.getInt("id", -1));

        // Fetch reservations for each restaurant
        ReservationDAO reservationDAO = db.reservationDAO();
        reservations = reservationDAO.getReservationsForRestaurants(getRestaurantIds(restaurants));

        // Fetch users who made the reservations
        UserDAO userDAO = db.userDAO();
        userList = new ArrayList<>();
        for (Reservation reservation : reservations) {
            User user = userDAO.getUserById(reservation.getUserId());
            if (user != null) {
                userList.add(user);
            }
        }

        // Set up the adapter
        UserAdapter userAdapter = new UserAdapter(userList, reservations, restaurants, this);
        recyclerView.setAdapter(userAdapter);

        // Set up navigation buttons
        navProfile = findViewById(R.id.nav_profile);
        navSignOut = findViewById(R.id.nav_signout);

        navProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ReservationsOnMyRestaurantsActivity.this, ProfileActivity.class);
            startActivity(intent);
        });

        navSignOut.setOnClickListener(v -> signOut());
    }

    private void signOut() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(ReservationsOnMyRestaurantsActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    // Helper method to get a list of restaurant IDs
    private List<Integer> getRestaurantIds(List<Restaurant> restaurants) {
        List<Integer> restaurantIds = new ArrayList<>();
        for (Restaurant restaurant : restaurants) {
            restaurantIds.add(restaurant.getRestaurantId());
        }
        return restaurantIds;
    }
}

