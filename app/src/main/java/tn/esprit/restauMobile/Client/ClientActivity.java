package tn.esprit.restauMobile.Client;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import tn.esprit.restauMobile.MainActivity;
import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.Restaurant.Restau.RestaurantAdapter;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.entities.Menu;
import tn.esprit.restauMobile.entities.Restaurant;

public class ClientActivity extends Activity {
    Button navProfile, navSettings, navSignOut, fetchMenusButton,navOrder,navajrec,mesrecs;
    SharedPreferences sharedPreferences;
    TextView clientNameTextView;
    RecyclerView recyclerView;
    List<Restaurant> restaurantList;
    List<Menu> menuList; // List for menus

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_client);

        sharedPreferences = getSharedPreferences("LoginPreferences", MODE_PRIVATE);
        String clientName = sharedPreferences.getString("username", "Client");

        clientNameTextView = findViewById(R.id.clientName);
        clientNameTextView.setText("Welcome, " + clientName + " !");

        // Initialize navbar buttons
        navProfile = findViewById(R.id.nav_profile);
        navSettings = findViewById(R.id.nav_settings);
        navOrder = findViewById(R.id.fetchOrderButton);
        navSignOut = findViewById(R.id.nav_signout);
        navajrec = findViewById(R.id.navajrec);
        mesrecs = findViewById(R.id.mesrecs);
        // Initialize RecyclerView
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Initialize the new Fetch Menus button
        fetchMenusButton = findViewById(R.id.fetchMenusButton);
        fetchMenusButton.setOnClickListener(v -> navigateToMenuListActivity());

        // Fetch restaurants
        AppDataBase db = AppDataBase.getAppDataBase(getApplicationContext());
        restaurantList = db.restaurantDAO().getAllRestaurants(); // Use the same method as in RestaurantActivity
        RestaurantAdapter restaurantAdapter = new RestaurantAdapter(this, restaurantList); // Reuse the adapter directly
        recyclerView.setAdapter(restaurantAdapter);

        navProfile.setOnClickListener(v -> {
            Intent intent = new Intent(ClientActivity.this, ProfileActivity.class);
            startActivity(intent);
        });
        navOrder.setOnClickListener(v->{
            Intent intent = new Intent(ClientActivity.this,OrderListActivity.class);
            startActivity(intent);
        });
        navSettings.setOnClickListener(v -> {
            Intent intent = new Intent(ClientActivity.this, ReservationActivity.class);
            startActivity(intent);
        });
        navajrec.setOnClickListener(v->{
            Intent  intent = new Intent(ClientActivity.this, AjouterReclamationActivity.class);
            startActivity(intent);
        });
        mesrecs.setOnClickListener(v->{
            Intent  intent = new Intent(ClientActivity.this, AfficherReclamationsActivity.class);
            startActivity(intent);
        });

        navSignOut.setOnClickListener(v -> signOut());
    }

    // Navigate to MenuListActivity when "Les Menus" is clicked
    private void navigateToMenuListActivity() {
        Intent intent = new Intent(ClientActivity.this, MenuListActivity.class);
        startActivity(intent);
    }

    private void signOut() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();

        Intent intent = new Intent(ClientActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
