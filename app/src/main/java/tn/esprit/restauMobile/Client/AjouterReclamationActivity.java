package tn.esprit.restauMobile.Client;


import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.entities.Reclamation;

public class AjouterReclamationActivity extends Activity {

    private EditText editTextMessage;
    private Button buttonAjouter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajouter_reclamation);

        editTextMessage = findViewById(R.id.editTextMessage);
        buttonAjouter = findViewById(R.id.buttonAjouterReclamation);

        buttonAjouter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ajouterReclamation();
            }
        });
    }

    private void ajouterReclamation() {
        String message = editTextMessage.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this, "Veuillez entrer un message", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences sharedPreferences = getSharedPreferences("LoginPreferences", Context.MODE_PRIVATE);
        int userId = sharedPreferences.getInt("id", -1);

        if (userId == -1) {
            Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
            return;
        }

        // Création de la réclamation
        Reclamation reclamation = new Reclamation();
        reclamation.setMessage(message);
        reclamation.setUserId(userId);

        // Ajout dans la base de données
        AppDataBase appDatabase = AppDataBase.getAppDataBase(this);
        new Thread(() -> {
            appDatabase.reclamationDAO().insertReclamation(reclamation);
            runOnUiThread(() -> Toast.makeText(this, "Réclamation ajoutée avec succès", Toast.LENGTH_SHORT).show());
            finish();
        }).start();
    }
}
