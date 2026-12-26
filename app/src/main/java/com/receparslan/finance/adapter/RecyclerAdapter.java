package com.receparslan.finance.adapter;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.receparslan.finance.R;
import com.receparslan.finance.databinding.RecyclerRowBinding;
import com.receparslan.finance.model.Equity;

import java.util.ArrayList;
import java.util.Locale;

public class RecyclerAdapter extends RecyclerView.Adapter<RecyclerAdapter.ViewHolder> {

    final ArrayList<Equity> equityArrayList; // List of equities to display

    public RecyclerAdapter(ArrayList<Equity> equityArrayList) {
        this.equityArrayList = equityArrayList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        RecyclerRowBinding binding = RecyclerRowBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Equity eq = equityArrayList.get(position);

        holder.binding.symbolTextView.setText(eq.getSymbol().replace(".IS", ""));
        holder.binding.nameTextView.setText(eq.getLongName() != null ? eq.getLongName() : eq.getShortName());
        holder.binding.priceTextView.setText(String.format(Locale.getDefault(), "%.2f ₺", eq.getPrice()));
        holder.binding.timeTextView.setText(eq.getTime());

        if (eq.isOpen()) {
            holder.binding.situationChip.setText(R.string.acik);
            holder.binding.situationChip.setChipBackgroundColorResource(R.color.chip_open_bg);
            holder.binding.situationChip.setTextColor(
                    ContextCompat.getColor(holder.binding.getRoot().getContext(), R.color.chip_open_text)
            );
        } else {
            holder.binding.situationChip.setText(R.string.kapali);
            holder.binding.situationChip.setChipBackgroundColorResource(R.color.chip_close_bg);
            holder.binding.situationChip.setTextColor(
                    ContextCompat.getColor(holder.binding.getRoot().getContext(), R.color.chip_close_text)
            );
        }

    }


    @Override
    public int getItemCount() {
        return equityArrayList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final RecyclerRowBinding binding;

        public ViewHolder(RecyclerRowBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
