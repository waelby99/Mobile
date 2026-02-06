package tn.esprit.restauMobile.Restaurant.Restau;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ArrayAdapter;

import java.util.List;

import tn.esprit.restauMobile.R;
import tn.esprit.restauMobile.entities.Commande;

public class CommandeAdapter extends ArrayAdapter<Commande> {

    public CommandeAdapter(Context context, List<Commande> commandes) {
        super(context, 0, commandes);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_commande, parent, false);
        }

        Commande commande = getItem(position);

        TextView menuIdText = convertView.findViewById(R.id.menuIdText);
        TextView dateText = convertView.findViewById(R.id.dateText);

        menuIdText.setText("Menu ID: " + commande.getMenuId());
        dateText.setText("Date: " + commande.getDate());

        return convertView;
    }
}
