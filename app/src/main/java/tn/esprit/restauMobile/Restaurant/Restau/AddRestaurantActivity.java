package tn.esprit.restauMobile.Restaurant.Restau;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import tn.esprit.restauMobile.Client.ProfileActivity;
import tn.esprit.restauMobile.MainActivity;
import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.Restaurant.RestaurantActivity;
import tn.esprit.restauMobile.Restaurant.Stock.MesStocksActivity;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.entities.Restaurant;

public class AddRestaurantActivity extends Activity {
    Button navHome, navProfile, navMesStocks, navSignOut,buttonSubmit;
    private EditText editTextName, editTextLocation;
    SharedPreferences sharedPreferences;

    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajouter_restaurant);
        sharedPreferences = getSharedPreferences("LoginPreferences", MODE_PRIVATE);
        // Retrieve user ID from SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("LoginPreferences", MODE_PRIVATE);
        userId = sharedPreferences.getInt("id", -1);

        // Check if user ID is valid
        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();

            return;
        }

        // Initialize UI components
        navHome = findViewById(R.id.nav_home);
        navProfile = findViewById(R.id.nav_profile);
        navMesStocks = findViewById(R.id.nav_mes_stocks);
        navSignOut = findViewById(R.id.nav_signout);
        editTextName = findViewById(R.id.edit_text_name);
        editTextLocation = findViewById(R.id.edit_text_location);
        buttonSubmit = findViewById(R.id.button_submit_restaurant);

        navHome.setOnClickListener(v ->
                startActivity(new Intent(AddRestaurantActivity.this, RestaurantActivity.class))
        );
        navProfile.setOnClickListener(v -> startActivity(new Intent(AddRestaurantActivity.this, ProfileActivity.class)));
        navMesStocks.setOnClickListener(v -> startActivity(new Intent(AddRestaurantActivity.this, MesStocksActivity.class)));
        navSignOut.setOnClickListener(v -> signOut());
        // Set up the button click listener to add the restaurant
        buttonSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addRestaurant();
            }
        });
    }
    private void signOut() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        Intent intent = new Intent(AddRestaurantActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    private void addRestaurant() {
        String name = editTextName.getText().toString().trim();
        String location = editTextLocation.getText().toString().trim();

        // Validate input
        if (name.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create Restaurant instance with user ID
        Restaurant restaurant = new Restaurant();
        restaurant.setName(name);
        restaurant.setLocation(location);
        restaurant.setUserId(userId);

        // Insert restaurant into the database
        AppDataBase db = AppDataBase.getAppDataBase(getApplicationContext());
        db.restaurantDAO().insertRestaurant(restaurant);

        Toast.makeText(this, "Restaurant added successfully", Toast.LENGTH_SHORT).show();
          // Close activity after adding the restaurant
    }
}
