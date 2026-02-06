package tn.esprit.restauMobile.Restaurant.Restau;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;



import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.daos.MenuDAO;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.entities.Menu;

public class AssignMenuActivity extends Activity {

    private EditText editName, editDescription, editPrice;
    private Button buttonSave;
    private int restaurantId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_assign_menu);  // Make sure to create this layout

        // Initialize views
        editName = findViewById(R.id.edit_name);
        editDescription = findViewById(R.id.edit_description);
        editPrice = findViewById(R.id.edit_price);
        buttonSave = findViewById(R.id.button_save);

        // Get restaurantId from intent
        restaurantId = getIntent().getIntExtra("restaurantId", -1);  // Default value is -1 if not found

        // Show a Toast to confirm restaurant ID is passed
        if (restaurantId != -1) {
            Toast.makeText(this, "Restaurant ID: " + restaurantId, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "No restaurant ID passed!", Toast.LENGTH_SHORT).show();
        }
        buttonSave.setOnClickListener(v -> {
            String name = editName.getText().toString();
            String description = editDescription.getText().toString();
            double price = Double.parseDouble(editPrice.getText().toString());
            Menu newMenu = new Menu();
            newMenu.setName(name);
            newMenu.setDescription(description);
            newMenu.setPrice(price);
            newMenu.setRestaurantId(restaurantId);
            saveMenu(newMenu);
        });
    }

    private void saveMenu(Menu menu) {
        MenuDAO menuDAO = AppDataBase.getAppDataBase(this).menuDAO();
        menuDAO.insertMenu(menu);
        Toast.makeText(this, "Menu assigned to restaurant", Toast.LENGTH_SHORT).show();
    }

}
