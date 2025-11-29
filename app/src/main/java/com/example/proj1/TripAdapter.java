package com.example.proj1;

import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TripAdapter
        extends RecyclerView.Adapter<TripAdapter.ViewHolder> {

    private List<Trips> trips;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Trips trip, int position);
    }

    public TripAdapter(List<Trips> trips, OnItemClickListener listener) {
        this.trips = trips;
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        CardView cardView = (CardView) LayoutInflater.from(parent.getContext())
                .inflate(R.layout.cardclass, parent, false);
        return new ViewHolder(cardView);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Trips trip = trips.get(position);

        holder.destination.setText(trip.getDestination());
        holder.dates.setText(trip.getStartDate() + " - " + trip.getEndDate());
        holder.description.setText(trip.getDescription());

        holder.btnEdit.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(trip, position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return trips.size();
    }

    public void updateTrips(List<Trips> newTrips) {
        trips = newTrips;
        notifyDataSetChanged();
    }

    // ViewHolder style identical to documentation example
    public static class ViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView destination;
        TextView dates;
        TextView description;
        Button btnEdit;

        public ViewHolder(CardView cardView) {
            super(cardView);
            this.cardView = cardView;
            destination = cardView.findViewById(R.id.tv_destination);
            dates = cardView.findViewById(R.id.tv_dates);
            description = cardView.findViewById(R.id.tv_description);
            btnEdit = cardView.findViewById(R.id.btn_edit);
        }
    }
}
