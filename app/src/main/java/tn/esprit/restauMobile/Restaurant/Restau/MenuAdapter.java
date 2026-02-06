package tn.esprit.restauMobile.Restaurant.Restau;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.daos.CommandeDAO;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.daos.MenuDAO;
import tn.esprit.restauMobile.entities.Commande;
import tn.esprit.restauMobile.entities.Menu;

public class MenuAdapter extends BaseAdapter {
    private Context context;
    private List<Menu> menuList;
    private String userRole;
    private MenuDAO menuDAO;

    public MenuAdapter(Context context, List<Menu> menuList) {
        this.context = context;
        this.menuList = menuList;
        menuDAO = AppDataBase.getAppDataBase(context).menuDAO();

        SharedPreferences sharedPreferences = context.getSharedPreferences("LoginPreferences", Context.MODE_PRIVATE);
        userRole = sharedPreferences.getString("role", "");
    }

    @Override
    public int getCount() {
        return menuList.size();
    }

    @Override
    public Object getItem(int position) {
        return menuList.get(position);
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
            view = inflater.inflate(R.layout.menu_item, parent, false);
        }

        Menu menu = menuList.get(position);

        TextView nameTextView = view.findViewById(R.id.menu_name);
        TextView descriptionTextView = view.findViewById(R.id.menu_description);
        TextView priceTextView = view.findViewById(R.id.menu_price);
        Button buttonModify = view.findViewById(R.id.button_modify);
        Button buttonDelete = view.findViewById(R.id.button_delete);
        Button buttonDetails = view.findViewById(R.id.button_details_commandes);
        Button buttonOrder = view.findViewById(R.id.button_reserve);

        nameTextView.setText(menu.getName());
        descriptionTextView.setText(menu.getDescription());
        priceTextView.setText(String.valueOf(menu.getPrice()));

        if ("ROLE_RESTAURANT".equals(userRole)) {
            buttonModify.setVisibility(View.VISIBLE);
            buttonDelete.setVisibility(View.VISIBLE);
            buttonDetails.setVisibility(View.VISIBLE);
            buttonOrder.setVisibility(View.GONE);
        } else if ("ROLE_CLIENT".equals(userRole)) {
            buttonOrder.setVisibility(View.VISIBLE);
            buttonModify.setVisibility(View.GONE);
            buttonDelete.setVisibility(View.GONE);
            buttonDetails.setVisibility(View.GONE);
        }

        buttonModify.setOnClickListener(v -> {
            // Handle Modify button click
            Toast.makeText(context, "Modify: " + menu.getName(), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(context, EditMenuActivity.class);
            intent.putExtra("menuId", menu.getMenuId());
            intent.putExtra("menuName", menu.getName());
            intent.putExtra("menuDescription", menu.getDescription());
            intent.putExtra("menuPrice", menu.getPrice());
            context.startActivity(intent);
        });

        buttonDelete.setOnClickListener(v -> {
            deleteMenu(menu, position);
        });

        // Navigate to MenuDetailsActivity when buttonDetails is clicked
        buttonDetails.setOnClickListener(v -> {
            // Handle Details button click, navigate to the details activity
            Toast.makeText(context, "Viewing details for " + menu.getName(), Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(context, MenuDetailsActivity.class);
            intent.putExtra("menuId", menu.getMenuId()); // Pass menu ID to the details activity
            context.startActivity(intent);
        });

        buttonOrder.setOnClickListener(v -> {
            // Get SharedPreferences for user ID
            SharedPreferences sharedPreferences = context.getSharedPreferences("LoginPreferences", Context.MODE_PRIVATE);
            int userId = sharedPreferences.getInt("id", -1);

            if (userId != -1) {
                // Format the current date for order (use SimpleDateFormat for lower API levels)
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                String orderDate = dateFormat.format(new Date());

                // Create a new Commande object
                Commande newCommande = new Commande();
                newCommande.setMenuId(menu.getMenuId());
                newCommande.setUserId(userId);
                newCommande.setDate(orderDate);

                // Insert the order into the database
                new Thread(() -> {
                    AppDataBase db = AppDataBase.getAppDataBase(context);
                    CommandeDAO commandeDAO = db.commandeDAO();
                    commandeDAO.insertCommande(newCommande);

                    // Update the UI
                    ((Activity) context).runOnUiThread(() -> {
                        Toast.makeText(context, "Order placed for " + menu.getName(), Toast.LENGTH_SHORT).show();
                    });
                }).start();
            } else {
                Toast.makeText(context, "User not found. Please log in again.", Toast.LENGTH_SHORT).show();
            }
        });


        return view;
    }

    private void deleteMenu(Menu menu, int position) {
        // Delete menu from database
        new Thread(() -> {
            menuDAO.deleteMenu(menu);  // This will delete the menu from the DB
            // Update the UI
            ((Activity) context).runOnUiThread(() -> {
                menuList.remove(position);
                notifyDataSetChanged();  // Refresh the ListView
                Toast.makeText(context, "Menu deleted", Toast.LENGTH_SHORT).show();
            });
        }).start();
    }
}
