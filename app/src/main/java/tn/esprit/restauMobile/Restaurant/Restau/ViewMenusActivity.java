package tn.esprit.restauMobile.Restaurant.Restau;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import java.util.List;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.daos.MenuDAO;
import tn.esprit.restauMobile.entities.Menu;

public class ViewMenusActivity extends Activity {

    private ListView listViewMenus;
    private MenuAdapter menuAdapter;
    private int restaurantId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.list_view_menus); // Create this layout

        listViewMenus = findViewById(R.id.list_view_menus);

        // Get the restaurant ID passed from the previous activity
        restaurantId = getIntent().getIntExtra("restaurantId", -1);

        if (restaurantId == -1) {
            Toast.makeText(this, "Invalid restaurant ID", Toast.LENGTH_SHORT).show();
            return;
        }

        // Get the list of menus for the restaurant
        MenuDAO menuDAO = AppDataBase.getAppDataBase(this).menuDAO();
        List<Menu> menus = menuDAO.getMenusByRestaurantId(restaurantId);

        // Set up the adapter to display menus
        menuAdapter = new MenuAdapter(this, menus);
        listViewMenus.setAdapter(menuAdapter);
    }
}
