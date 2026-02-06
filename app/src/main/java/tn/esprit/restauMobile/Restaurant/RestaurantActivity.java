package tn.esprit.restauMobile.Restaurant;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import android.os.AsyncTask;

import tn.esprit.restauMobile.Client.AfficherReclamationsActivity;
import tn.esprit.restauMobile.Client.AjouterReclamationActivity;
import tn.esprit.restauMobile.Client.ClientActivity;
import tn.esprit.restauMobile.Client.ProfileActivity;
import tn.esprit.restauMobile.MainActivity;
import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.Restaurant.Restau.CommandesActivity;
import tn.esprit.restauMobile.Restaurant.Restau.ReservationsOnMyRestaurantsActivity;
import tn.esprit.restauMobile.Restaurant.Restau.RestaurantAdapter;
import tn.esprit.restauMobile.Restaurant.Stock.MesStocksActivity;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.entities.Restaurant;

public class RestaurantActivity extends Activity {
    Button navHome, navProfile, navMesStocks, navSignOut, navReservations, addRestaurantButton, navajrec, mesrecs;
    SharedPreferences sharedPreferences;
    RecyclerView recyclerView;
    RestaurantAdapter restaurantAdapter;
    List<Restaurant> restaurantList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restaurant);

        // Initialiser SharedPreferences
        sharedPreferences = getSharedPreferences("LoginPreferences", MODE_PRIVATE);

        // Initialiser les boutons de la barre de navigation et le bouton d'ajout de restaurant
        navHome = findViewById(R.id.nav_home);

        navSignOut = findViewById(R.id.nav_signout);
        navReservations = findViewById(R.id.nav_reservations);
        addRestaurantButton = findViewById(R.id.add_restaurant_button);
        Button navCommandes = findViewById(R.id.nav_commandes);

        // Récupérer l'ID de l'utilisateur à partir de SharedPreferences
        int userId = sharedPreferences.getInt("id", -1);

        // Configurer le RecyclerView
        recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Charger les restaurants depuis la base de données dans un thread de fond
        new LoadRestaurantsTask().execute(userId);

        navajrec = findViewById(R.id.navajrec);
        mesrecs = findViewById(R.id.mesrecs);

        // Listener pour le bouton d'ajout de restaurant
        addRestaurantButton.setOnClickListener(v -> {
            Intent intent = new Intent(RestaurantActivity.this, tn.esprit.restauMobile.Restaurant.Restau.AddRestaurantActivity.class);
            intent.putExtra("id", userId);
            startActivity(intent);
        });

        // Listener pour les boutons de navigation
        navHome.setOnClickListener(v -> startActivity(new Intent(RestaurantActivity.this, RestaurantActivity.class)));
        navSignOut.setOnClickListener(v -> signOut());
        navReservations.setOnClickListener(v -> {
            Intent intent = new Intent(RestaurantActivity.this, ReservationsOnMyRestaurantsActivity.class);
            startActivity(intent);
        });

        navajrec.setOnClickListener(v -> {
            Intent intent = new Intent(RestaurantActivity.this, AjouterReclamationActivity.class);
            startActivity(intent);
        });

        mesrecs.setOnClickListener(v -> {
            Intent intent = new Intent(RestaurantActivity.this, AfficherReclamationsActivity.class);
            startActivity(intent);
        });
    }

    // Méthode pour gérer la déconnexion
    private void signOut() {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.clear();
        editor.apply();
        Intent intent = new Intent(RestaurantActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    // AsyncTask to load restaurants in the background
    private class LoadRestaurantsTask extends AsyncTask<Integer, Void, List<Restaurant>> {
        @Override
        protected List<Restaurant> doInBackground(Integer... params) {
            int userId = params[0];
            AppDataBase db = AppDataBase.getAppDataBase(getApplicationContext());
            return db.restaurantDAO().getRestaurantByUserId(userId);
        }

        @Override
        protected void onPostExecute(List<Restaurant> restaurants) {
            super.onPostExecute(restaurants);
            restaurantList = restaurants;
            restaurantAdapter = new RestaurantAdapter(RestaurantActivity.this, restaurantList);
            recyclerView.setAdapter(restaurantAdapter);
        }
    }

    // Méthode pour gérer les résultats d'une activité (par exemple, l'édition d'un restaurant)
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 1 && resultCode == RESULT_OK) {
            Restaurant updatedRestaurant = (Restaurant) data.getSerializableExtra("updatedRestaurant");
            if (updatedRestaurant != null) {
                // Mettre à jour l'adaptateur avec le restaurant mis à jour
                int position = findRestaurantPositionById(updatedRestaurant.getRestaurantId());
                if (position >= 0) {
                    restaurantAdapter.updateRestaurant(updatedRestaurant, position);
                }
            }
        }
    }

    // Méthode pour trouver la position d'un restaurant dans la liste
    private int findRestaurantPositionById(int restaurantId) {
        for (int i = 0; i < restaurantList.size(); i++) {
            if (restaurantList.get(i).getRestaurantId() == restaurantId) {
                return i;
            }
        }
        return -1;
    }
}
