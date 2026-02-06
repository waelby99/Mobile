package tn.esprit.restauMobile.Restaurant.Restau;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.daos.RestaurantDAO;
import tn.esprit.restauMobile.entities.Reservation;
import tn.esprit.restauMobile.entities.Restaurant;

public class RestaurantAdapter extends RecyclerView.Adapter<RestaurantAdapter.RestaurantViewHolder> {
    private List<Restaurant> restaurantList;
    private String userRole;
    private Context context;
    private RestaurantDAO restaurantDAO;

    public RestaurantAdapter(Context context, List<Restaurant> restaurantList) {
        this.context = context;
        this.restaurantList = restaurantList;

        restaurantDAO = AppDataBase.getAppDataBase(context).restaurantDAO();

        SharedPreferences sharedPreferences = context.getSharedPreferences("LoginPreferences", Context.MODE_PRIVATE);
        userRole = sharedPreferences.getString("role", "");
    }

    @Override
    public RestaurantViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.restaurant_card, parent, false);
        return new RestaurantViewHolder(view);
    }

    @Override
    public void onBindViewHolder(RestaurantViewHolder holder, int position) {
        Restaurant restaurant = restaurantList.get(position);
        holder.nameTextView.setText(restaurant.getName());
        holder.locationTextView.setText(restaurant.getLocation());

        if ("ROLE_RESTAURANT".equals(userRole)) {
            holder.buttonAssignMenu.setVisibility(View.VISIBLE);
            holder.buttonModify.setVisibility(View.VISIBLE);
            holder.buttonDelete.setVisibility(View.VISIBLE);
            holder.buttonReserve.setVisibility(View.GONE); // Hide "Reserve"
            holder.buttonViewMenus.setVisibility(View.VISIBLE); // Show "View Menus"
        } else if ("ROLE_CLIENT".equals(userRole)) {
            // Show "Reserve" for ROLE_CLIENT
            holder.buttonReserve.setVisibility(View.VISIBLE);
            holder.buttonAssignMenu.setVisibility(View.GONE);
            holder.buttonModify.setVisibility(View.GONE);
            holder.buttonDelete.setVisibility(View.GONE);
            holder.buttonViewMenus.setVisibility(View.VISIBLE); // Show "View Menus"
        }

        holder.buttonReserve.setOnClickListener(v -> {
            // Get the current date in the desired format
            String currentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());

            // Get user ID from SharedPreferences
            SharedPreferences sharedPreferences = context.getSharedPreferences("LoginPreferences", Context.MODE_PRIVATE);
            int userId = sharedPreferences.getInt("id", -1);

            if (userId != -1) {
                // Create the Reservation object
                Reservation reservation = new Reservation();
                reservation.setRestaurantId(restaurant.getRestaurantId());
                reservation.setUserId(userId);
                reservation.setDate(currentDate);

                // Insert the reservation into the database
                AppDataBase db = AppDataBase.getAppDataBase(context);
                db.reservationDAO().insertReservation(reservation);

                Toast.makeText(context, "Reservation made for " + restaurant.getName(), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show();
            }
        });

        // Handle the "View Menus" button click
        holder.buttonViewMenus.setOnClickListener(v -> {
            Intent intent = new Intent(context, ViewMenusActivity.class);
            intent.putExtra("restaurantId", restaurant.getRestaurantId());

            context.startActivity(intent);
        });
        holder.buttonModify.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditRestaurantActivity.class);
            intent.putExtra("restaurantId", restaurant.getRestaurantId());
            context.startActivity(intent);
        });
        holder.buttonDelete.setOnClickListener(v -> {
            // Perform the delete action for the restaurant
            deleteRestaurant(restaurant, position);
        });
        holder.buttonAssignMenu.setOnClickListener(v -> {
            Intent intent = new Intent(context, AssignMenuActivity.class);
            intent.putExtra("restaurantId", restaurant.getRestaurantId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return restaurantList.size();
    }

    private void deleteRestaurant(Restaurant restaurant, int position) {
        restaurantDAO.deleteRestaurant(restaurant);
        restaurantList.remove(position);
        notifyItemRemoved(position);
        Toast.makeText(context, "Restaurant deleted", Toast.LENGTH_SHORT).show();
    }

    public void updateRestaurant(Restaurant restaurant, int position) {
        restaurantList.set(position, restaurant);
        notifyItemChanged(position);
    }

    public class RestaurantViewHolder extends RecyclerView.ViewHolder {
        TextView nameTextView;
        TextView locationTextView;
        Button buttonModify;
        Button buttonDelete;
        Button buttonAssignMenu;
        Button buttonReserve;
        Button buttonViewMenus;

        public RestaurantViewHolder(View itemView) {
            super(itemView);
            nameTextView = itemView.findViewById(R.id.restaurant_name);
            locationTextView = itemView.findViewById(R.id.restaurant_location);
            buttonModify = itemView.findViewById(R.id.button_modify);
            buttonDelete = itemView.findViewById(R.id.button_delete);
            buttonAssignMenu = itemView.findViewById(R.id.button_assign_menu);
            buttonReserve = itemView.findViewById(R.id.button_reserve);
            buttonViewMenus = itemView.findViewById(R.id.button_view_menus);
        }
    }
}
