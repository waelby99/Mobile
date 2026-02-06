package tn.esprit.restauMobile.Restaurant.Restau;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;
import android.widget.Button;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.daos.MenuDAO;
import tn.esprit.restauMobile.entities.Menu;

public class EditMenuActivity extends Activity {
    private EditText editMenuName, editMenuDescription, editMenuPrice;
    private int menuId;
    private String menuName, menuDescription;
    private double menuPrice;
    private MenuDAO menuDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_menu);

        // Initialize the EditText fields
        editMenuName = findViewById(R.id.edit_menu_name);
        editMenuDescription = findViewById(R.id.edit_menu_description);
        editMenuPrice = findViewById(R.id.edit_menu_price);

        // Get the menuDAO instance
        menuDAO = AppDataBase.getAppDataBase(this).menuDAO();

        // Get data passed via the Intent
        Intent intent = getIntent();
        menuId = intent.getIntExtra("menuId", -1);
        menuName = intent.getStringExtra("menuName");
        menuDescription = intent.getStringExtra("menuDescription");
        menuPrice = intent.getDoubleExtra("menuPrice", 0);

        // Set the data into the fields
        if (menuId != -1) {
            editMenuName.setText(menuName);
            editMenuDescription.setText(menuDescription);
            editMenuPrice.setText(String.valueOf(menuPrice));
        }

        // Save button click listener
        Button buttonSave = findViewById(R.id.button_save);
        buttonSave.setOnClickListener(v -> {
            String updatedName = editMenuName.getText().toString();
            String updatedDescription = editMenuDescription.getText().toString();
            double updatedPrice = 0;

            // Validate the price input
            try {
                updatedPrice = Double.parseDouble(editMenuPrice.getText().toString());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid price format", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save the updated menu details
            if (!updatedName.isEmpty() && !updatedDescription.isEmpty()) {
                updateMenuDetails(updatedName, updatedDescription, updatedPrice);
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateMenuDetails(String name, String description, double price) {
        new Thread(() -> {
            // Create the updated menu object
            Menu updatedMenu = new Menu();
            updatedMenu.setMenuId(menuId); // Set the menuId to ensure the correct record is updated
            updatedMenu.setName(name);
            updatedMenu.setDescription(description);
            updatedMenu.setPrice(price);

            // Update the menu in the database
            menuDAO.updateMenu(updatedMenu);

            runOnUiThread(() -> {
                // Display a success message
                Toast.makeText(this, "Menu updated: " + name, Toast.LENGTH_SHORT).show();

                // Optionally, you can return to the previous activity after the update
                // finish();
            });
        }).start();
    }
}
