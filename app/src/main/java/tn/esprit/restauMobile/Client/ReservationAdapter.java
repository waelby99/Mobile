package tn.esprit.restauMobile.Client;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.entities.Reservation;
import tn.esprit.restauMobile.database.AppDataBase;
import tn.esprit.restauMobile.daos.ReservationDAO;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ReservationViewHolder> {
    private List<Reservation> reservationList;
    private Context context;

    public ReservationAdapter(List<Reservation> reservationList, Context context) {
        this.reservationList = reservationList;
        this.context = context;
    }

    @Override
    public ReservationViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_reservation, parent, false);
        return new ReservationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ReservationViewHolder holder, int position) {
        Reservation reservation = reservationList.get(position);
        holder.reservationTextView.setText("Reservation ID: " + reservation.getReservationId());

        holder.deleteButton.setOnClickListener(v -> {
            // Delete reservation from database
            AppDataBase db = AppDataBase.getAppDataBase(context);
            ReservationDAO reservationDAO = db.reservationDAO();
            reservationDAO.deleteReservation(reservation);
            Toast.makeText(context, "Reservation deleted", Toast.LENGTH_SHORT).show();
            reservationList.remove(position);
            notifyItemRemoved(position);
        });
    }

    @Override
    public int getItemCount() {
        return reservationList.size();
    }

    public class ReservationViewHolder extends RecyclerView.ViewHolder {
        TextView reservationTextView;
        Button deleteButton;

        public ReservationViewHolder(View itemView) {
            super(itemView);
           // reservationTextView = itemView.findViewById(R.id.reservationTextView);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
