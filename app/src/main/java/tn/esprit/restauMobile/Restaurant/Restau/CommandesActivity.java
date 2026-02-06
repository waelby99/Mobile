package tn.esprit.restauMobile.Restaurant.Restau;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.entities.Commande;
import tn.esprit.restauMobile.entities.Restaurant;

public class CommandesActivity extends Activity {

    private ListView commandeListView;
    private List<Commande> commandes;
    private CommandeAdapter commandeAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_commandes);

        // Initialiser ListView
        commandeListView = findViewById(R.id.commandeListView);

        // Obtenir l'ID utilisateur à partir de SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("LoginPreferences", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("id", -1);

        if (userId != -1) {
            // Récupérer les commandes pour les restaurants de l'utilisateur
            AppDataBase database = AppDataBase.getAppDataBase(this);
            commandes = getCommandesForUserRestaurants(userId, database);

            // Configurer l'adaptateur pour la ListView
            commandeAdapter = new CommandeAdapter(this, commandes);
            commandeListView.setAdapter(commandeAdapter);
        } else {
            Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
        }
    }

    private List<Commande> getCommandesForUserRestaurants(int userId, AppDataBase database) {
        List<Commande> allCommandes = new ArrayList<>();
        List<Restaurant> userRestaurants = database.restaurantDAO().getRestaurantByUserId(userId);

        for (Restaurant restaurant : userRestaurants) {
            allCommandes.addAll(database.commandeDAO().getCommandesByRestaurantId(restaurant.getRestaurantId()));
        }
        return allCommandes;
    }
}
