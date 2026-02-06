package tn.esprit.restauMobile.Restaurant.Restau;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.daos.ReservationDAO;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.entities.Reservation;
import tn.esprit.restauMobile.entities.Restaurant;
import tn.esprit.restauMobile.entities.User;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.UserViewHolder> {

    private List<User> userList;
    private Context context;
    private List<Reservation> reservationList;  // List of reservations
    private List<Restaurant> restaurantList;  // List of restaurants

    public UserAdapter(List<User> userList, List<Reservation> reservationList, List<Restaurant> restaurantList, Context context) {
        this.userList = userList;
        this.reservationList = reservationList;
        this.restaurantList = restaurantList;
        this.context = context;
    }

    @Override
    public UserViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(context).inflate(R.layout.item_reservation, parent, false);
        return new UserViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(UserViewHolder holder, int position) {
        // Ensure we are not out of bounds
        if (position < userList.size() && position < reservationList.size()) {
            User user = userList.get(position);
            Reservation reservation = reservationList.get(position);

            // Fetch the restaurant name based on reservation's restaurant ID
            String restaurantName = getRestaurantNameById(reservation.getRestaurantId());

            holder.restaurantNameTextView.setText(restaurantName);
            holder.userNameTextView.setText(user.getLogin());

            // Set up the "Delete" button
            holder.deleteButton.setOnClickListener(v -> {
                // Implement delete reservation logic here
                deleteReservation(reservation);
            });
        }
    }

    @Override
    public int getItemCount() {
        // Ensure we return the correct item count based on the data available
        return Math.min(userList.size(), reservationList.size());
    }

    public class UserViewHolder extends RecyclerView.ViewHolder {
        TextView restaurantNameTextView, userNameTextView;
        Button deleteButton;

        public UserViewHolder(View itemView) {
            super(itemView);
            restaurantNameTextView = itemView.findViewById(R.id.restaurantName);
            userNameTextView = itemView.findViewById(R.id.userName);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }

    private String getRestaurantNameById(int restaurantId) {
        for (Restaurant restaurant : restaurantList) {
            if (restaurant.getRestaurantId() == restaurantId) {
                return restaurant.getName();
            }
        }
        return "Unknown Restaurant";  // Return a default value if not found
    }

    private void deleteReservation(Reservation reservation) {
        // Implement delete logic, like calling the DAO to remove the reservation
        ReservationDAO reservationDAO = AppDataBase.getAppDataBase(context).reservationDAO();
        reservationDAO.deleteReservation(reservation);

        // Optionally refresh the list or notify the adapter
        int position = reservationList.indexOf(reservation);
        if (position != -1) {
            reservationList.remove(position);
            notifyItemRemoved(position);  // More efficient than notifyDataSetChanged
        }
    }
}
