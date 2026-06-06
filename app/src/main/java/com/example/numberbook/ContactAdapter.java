package com.example.numberbook;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adapter RecyclerView pour afficher la liste des contacts.
 *
 * Utilise le layout item_contact.xml (carte sombre avec bordure bleue).
 * La première lettre du nom est affichée comme avatar circulaire.
 */
public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ContactViewHolder> {

    private List<Contact> contacts;

    public ContactAdapter(List<Contact> contacts) {
        this.contacts = contacts;
    }

    @NonNull
    @Override
    public ContactViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_contact, parent, false);
        return new ContactViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ContactViewHolder holder, int position) {
        Contact contact = contacts.get(position);

        holder.tvName.setText(contact.getName());
        holder.tvPhone.setText(contact.getPhone());

        // Afficher la première lettre du nom comme avatar
        if (contact.getName() != null && !contact.getName().isEmpty()) {
            holder.tvAvatar.setText(String.valueOf(contact.getName().charAt(0)).toUpperCase());
        } else {
            holder.tvAvatar.setText("?");
        }
    }

    @Override
    public int getItemCount() {
        return contacts.size();
    }

    /**
     * Met à jour la liste de contacts et rafraîchit l'affichage.
     * Appelée après chargement, synchronisation ou recherche.
     */
    public void updateData(List<Contact> newContacts) {
        this.contacts = newContacts;
        notifyDataSetChanged();
    }

    /** ViewHolder : références aux vues d'une carte contact */
    static class ContactViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvName, tvPhone;

        public ContactViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            tvName   = itemView.findViewById(R.id.tvContactName);
            tvPhone  = itemView.findViewById(R.id.tvContactPhone);
        }
    }
}
