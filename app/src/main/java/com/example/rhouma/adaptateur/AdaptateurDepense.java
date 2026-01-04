package com.example.rhouma.adaptateur;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rhouma.ActiviteDetailDepense;
import com.example.rhouma.R;
import com.example.rhouma.modele.Depense;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdaptateurDepense extends RecyclerView.Adapter<AdaptateurDepense.VueDepense> {

    private List<Depense> depenses = new ArrayList<>();
    private Context contexte;

    public AdaptateurDepense(Context contexte) {
        this.contexte = contexte;
    }

    @NonNull
    @Override
    public VueDepense onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vue = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.expense_item, parent, false);
        return new VueDepense(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull VueDepense holder, int position) {
        Depense depenseActuelle = depenses.get(position);
        holder.categorieDepense.setText(depenseActuelle.getCategorie());
        holder.dateDepense.setText(depenseActuelle.getDate());
        holder.montantDepense.setText(String.format(Locale.US, "$%.2f", depenseActuelle.getMontant()));

        if (depenseActuelle.getNotes() != null && !depenseActuelle.getNotes().isEmpty()) {
            holder.notesDepense.setText(depenseActuelle.getNotes());
            holder.notesDepense.setVisibility(View.VISIBLE);
        } else {
            holder.notesDepense.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(contexte, ActiviteDetailDepense.class);
            intent.putExtra("ID_DEPENSE", depenseActuelle.getId());
            contexte.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return depenses.size();
    }

    public void definirDepenses(List<Depense> depenses) {
        this.depenses = depenses;
        notifyDataSetChanged();
    }

    public static class VueDepense extends RecyclerView.ViewHolder {
        TextView categorieDepense;
        TextView dateDepense;
        TextView notesDepense;
        TextView montantDepense;

        public VueDepense(@NonNull View itemView) {
            super(itemView);
            categorieDepense = itemView.findViewById(R.id.texteCategorie);
            dateDepense = itemView.findViewById(R.id.texteDate);
            notesDepense = itemView.findViewById(R.id.texteNotes);
            montantDepense = itemView.findViewById(R.id.texteMontant);
        }
    }
}