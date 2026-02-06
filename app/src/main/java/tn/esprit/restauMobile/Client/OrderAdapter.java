package tn.esprit.restauMobile.Client;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.daos.CommandeDAO;
import tn.esprit.restauMobile.entities.Commande;
import tn.esprit.restauMobile.entities.Reclamation;

public class OrderAdapter extends BaseAdapter {
    private Context context;
    private List<Commande> orderList;
    private CommandeDAO commandeDAO;

    public OrderAdapter(Context context, List<Commande> orderList) {
        this.context = context;
        this.orderList = orderList;
        this.commandeDAO = AppDataBase.getAppDataBase(context).commandeDAO();
    }

    @Override
    public int getCount() {
        return orderList.size();
    }

    @Override
    public Object getItem(int position) {
        return orderList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View view = convertView;
        if (view == null) {
            LayoutInflater inflater = (LayoutInflater) context.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
            view = inflater.inflate(R.layout.order_item, parent, false);
        }

        Commande order = orderList.get(position);

        TextView orderIdTextView = view.findViewById(R.id.order_id);
        TextView orderDateTextView = view.findViewById(R.id.order_date);
        Button deleteButton = view.findViewById(R.id.button_delete_order);

        orderIdTextView.setText("Order ID: " + order.getCommandeId());
        orderDateTextView.setText("Date: " + order.getDate());

        deleteButton.setOnClickListener(v -> deleteOrder(order, position));

        return view;
    }

    private void deleteOrder(Commande order, int position) {
        new Thread(() -> {
            commandeDAO.deleteCommande(order);  // Delete from database
            ((Activity) context).runOnUiThread(() -> {
                orderList.remove(position);  // Update list and notify adapter
                notifyDataSetChanged();
                Toast.makeText(context, "Order deleted", Toast.LENGTH_SHORT).show();
            });
        }).start();
    }

    public static class AjouterReclamationActivity extends AppCompatActivity {

        private EditText editTextMessage;
        private Button buttonAjouter;

        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_ajouter_reclamation);

            editTextMessage = findViewById(R.id.editTextMessage);
            buttonAjouter = findViewById(R.id.buttonAjouterReclamation);

            // Définir le comportement du bouton "Ajouter"
            buttonAjouter.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ajouterReclamation();
                }
            });
        }

        // Méthode pour ajouter une réclamation
        private void ajouterReclamation() {
            String message = editTextMessage.getText().toString().trim();

            if (message.isEmpty()) {
                Toast.makeText(this, "Veuillez entrer un message", Toast.LENGTH_SHORT).show();
                return;
            }

            // Récupération de l'ID utilisateur depuis SharedPreferences
            SharedPreferences sharedPreferences = getSharedPreferences("MyPrefs", Context.MODE_PRIVATE);
            int userId = sharedPreferences.getInt("userId", -1);

            // Vérification de la présence de l'ID utilisateur
            if (userId == -1) {
                Toast.makeText(this, "Utilisateur non connecté", Toast.LENGTH_SHORT).show();
                return;
            }

            // Création de l'objet Réclamation avec le message et l'ID utilisateur
            Reclamation reclamation = new Reclamation();
            reclamation.setMessage(message);
            reclamation.setUserId(userId);

            // Insertion de la réclamation dans la base de données
            AppDataBase appDatabase = AppDataBase.getAppDataBase(this);
            new Thread(() -> {
                appDatabase.reclamationDAO().insertReclamation(reclamation);

                // Affichage d'un message de succès sur le thread principal
                runOnUiThread(() -> Toast.makeText(this, "Réclamation ajoutée avec succès", Toast.LENGTH_SHORT).show());

                finish();
            }).start();
        }
    }
}
