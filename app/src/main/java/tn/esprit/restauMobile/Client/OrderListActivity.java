package tn.esprit.restauMobile.Client;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import java.util.List;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.daos.CommandeDAO;
import tn.esprit.restauMobile.entities.Commande;

public class OrderListActivity extends Activity {
    private ListView orderListView;
    private OrderAdapter orderAdapter;
    private List<Commande> orderList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_list);

        // Initialize database and DAO
        AppDataBase db = AppDataBase.getAppDataBase(getApplicationContext());
        CommandeDAO commandeDAO = db.commandeDAO();

        // Retrieve list of commandes
        int userId = getUserIdFromSharedPreferences();  // Replace with actual method to get user ID
        orderList = commandeDAO.getCommandesByUserId(userId);

        // Set up ListView and Adapter
        orderListView = findViewById(R.id.order_list_view);
        orderAdapter = new OrderAdapter(this, orderList);
        orderListView.setAdapter(orderAdapter);
    }

    private int getUserIdFromSharedPreferences() {
        return getSharedPreferences("LoginPreferences", MODE_PRIVATE).getInt("id", -1);
    }
}
