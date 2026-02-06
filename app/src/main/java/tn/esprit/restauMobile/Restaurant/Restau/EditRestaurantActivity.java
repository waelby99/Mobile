package tn.esprit.restauMobile.Restaurant.Restau;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.Button;

import androidx.room.Room;

import tn.esprit.restauMobile.Client.ProfileActivity;
import tn.esprit.restauMobile.MainActivity;
import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.Restaurant.RestaurantActivity;
import tn.esprit.restauMobile.Restaurant.Stock.MesStocksActivity;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.daos.RestaurantDAO;
import tn.esprit.restauMobile.entities.Restaurant;
import tn.esprit.restauMobile.entities.User;

public class EditRestaurantActivity extends Activity {
    private EditText editName, editLocation;
    SharedPreferences sharedPreferences;
    private int restaurantId;
    private String restaurantName, restaurantLocation;
    private RestaurantDAO restaurantDAO;
    Button navHome, navProfile, navMesStocks, navSignOut;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_restaurant);

        // Initialiser les champs de texte
        editName = findViewById(R.id.edit_name);
        editLocation = findViewById(R.id.edit_location);
        navHome = findViewById(R.id.nav_home);
        navProfile = findViewById(R.id.nav_profile);
        navMesStocks = findViewById(R.id.nav_mes_stocks);
        navSignOut = findViewById(R.id.nav_signout);
        sharedPreferences = getSharedPreferences("LoginPreferences", MODE_PRIVATE);

        // Récupérer l'instance de RestaurantDAO
        restaurantDAO = AppDataBase.getAppDataBase(this).restaurantDAO();

        navHome.setOnClickListener(v -> startActivity(new Intent(EditRestaurantActivity.this, RestaurantActivity.class)));
        navProfile.setOnClickListener(v -> startActivity(new Intent(EditRestaurantActivity.this, ProfileActivity.class)));
        navMesStocks.setOnClickListener(v -> startActivity(new Intent(EditRestaurantActivity.this, MesStocksActivity.class)));
        navSignOut.setOnClickListener(v -> signOut());

        // Récupérer les données de l'intent
        Intent intent = getIntent();
        restaurantId = intent.getIntExtra("restaurantId", -1);
        restaurantName = intent.getStringExtra("restaurantName");
        restaurantLocation = intent.getStringExtra("restaurantLocation");

        // Afficher les informations dans les champs de texte
        if (restaurantId != -1) {
            editName.setText(restaurantName);
            editLocation.setText(restaurantLocation);
        }

        // Ajouter un bouton pour sauvegarder les modifications
        Button buttonSave = findViewById(R.id.button_save);
        buttonSave.setOnClickListener(v -> {
            String updatedName = editName.getText().toString();
            String updatedLocation = editLocation.getText().toString();

            // Sauvegarder les modifications
            updateRestaurantDetails(restaurantId, updatedName, updatedLocation);
        });
    }

    private void updateRestaurantDetails(int restaurantId, String name, String location) {
        new Thread(() -> {
            try {
                // Récupérer l'utilisateur correspondant à userId
                int userId = AppDataBase.getAppDataBase(this).restaurantDAO().getRestaurantById(restaurantId).getUserId();
                User user = AppDataBase.getAppDataBase(this).userDAO().getUserById(userId); // Méthode à implémenter dans ton UserDAO

                if (user != null) {
                    // Si l'utilisateur existe, procéder à la mise à jour du restaurant
                    Restaurant updatedRestaurant = new Restaurant();
                    updatedRestaurant.setRestaurantId(restaurantId);
                    updatedRestaurant.setName(name);
                    updatedRestaurant.setLocation(location);
                    updatedRestaurant.setUserId(userId);

                    restaurantDAO.updateRestaurant(updatedRestaurant);

                    // Update UI on the main thread
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Restaurant modifié : " + name, Toast.LENGTH_SHORT).show();
                        editName.setText(name);
                        editLocation.setText(location);
                    });
                } else {
                    // Handle case where user is not found
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Utilisateur non trouvé pour ce restaurant", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                // Handle any exceptions and display error
                runOnUiThread(() -> {
                    Toast.makeText(this, "Erreur lors de la mise à jour du restaurant", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void signOut() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        Intent intent = new Intent(EditRestaurantActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
