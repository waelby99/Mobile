package tn.esprit.restauMobile.Client;


import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ListView;

import java.util.List;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.Restaurant.Restau.MenuAdapter;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.daos.MenuDAO;
import tn.esprit.restauMobile.entities.Menu;

public class MenuListActivity extends Activity {

    ListView menuListView;
    MenuAdapter menuAdapter;
    List<Menu> menuList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_list);  // Make sure you have the correct layout for this activity

        // Fetch all menus from the database
        AppDataBase db = AppDataBase.getAppDataBase(getApplicationContext());
        MenuDAO menuDAO = db.menuDAO();
        menuList = menuDAO.getAllMenus();  // Assuming this method exists to fetch all menus

        // Set up the ListView and Adapter
        menuListView = findViewById(R.id.menu_list_view);
        menuAdapter = new MenuAdapter(this, menuList);
        menuListView.setAdapter(menuAdapter);
    }
}
