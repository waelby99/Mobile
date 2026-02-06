package tn.esprit.restauMobile.Client;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.entities.Reclamation;

public class AfficherReclamationsActivity extends Activity {

    private LinearLayout linearLayoutReclamations;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_afficher_reclamations);

        linearLayoutReclamations = findViewById(R.id.linearLayoutReclamations);

        afficherReclamations();
    }

    private void afficherReclamations() {
        // Récupération de l'ID utilisateur depuis SharedPreferences
        SharedPreferences sharedPreferences = getSharedPreferences("LoginPreferences", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            return;
        }

        // Charger les réclamations de la base de données
        AppDataBase appDatabase = AppDataBase.getAppDataBase(this);
        new Thread(() -> {
            List<Reclamation> reclamations = appDatabase.reclamationDAO().getReclamationsByUserId(userId);

            // Afficher les réclamations sur le thread principal
            runOnUiThread(() -> {
                for (Reclamation reclamation : reclamations) {
                    ajouterReclamationView(reclamation);
                }
            });
        }).start();
    }

    private void ajouterReclamationView(Reclamation reclamation) {
        // Créer une vue pour chaque réclamation
        LinearLayout reclamationLayout = new LinearLayout(this);
        reclamationLayout.setOrientation(LinearLayout.HORIZONTAL);
        reclamationLayout.setPadding(16, 16, 16, 16);

        // Ajouter un TextView pour le message
        TextView textViewMessage = new TextView(this);
        textViewMessage.setText(reclamation.getMessage());
        textViewMessage.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
        reclamationLayout.addView(textViewMessage);

        // Ajouter un bouton "Supprimer"
        Button buttonSupprimer = new Button(this);
        buttonSupprimer.setText("Supprimer");
        buttonSupprimer.setOnClickListener(view -> supprimerReclamation(reclamation));
        reclamationLayout.addView(buttonSupprimer);

        // Ajouter cette vue au LinearLayout principal
        linearLayoutReclamations.addView(reclamationLayout);
    }

    private void supprimerReclamation(Reclamation reclamation) {
        // Supprimer la réclamation de la base de données
        AppDataBase appDatabase = AppDataBase.getAppDataBase(this);
        new Thread(() -> {
            appDatabase.reclamationDAO().deleteReclamation(reclamation);

            // Mettre à jour l'interface utilisateur sur le thread principal
            runOnUiThread(() -> {
                Toast.makeText(this, "Réclamation supprimée", Toast.LENGTH_SHORT).show();
                linearLayoutReclamations.removeAllViews();
                afficherReclamations();
            });
        }).start();
    }
}
