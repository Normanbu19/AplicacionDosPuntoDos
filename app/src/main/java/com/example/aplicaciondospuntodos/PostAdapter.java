package com.example.aplicaciondospuntodos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PostAdapter extends ArrayAdapter<Post> {

    private Set<Integer> selectedPositions = new HashSet<>(); // 🔹 guarda los seleccionados

    public PostAdapter(Context context, List<Post> posts) {
        super(context, 0, posts);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Post post = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_post, parent, false);
        }

        TextView tvTitle = convertView.findViewById(R.id.tvTitle);
        TextView tvBody = convertView.findViewById(R.id.tvBody);

        tvTitle.setText(post.getId() + ". " + post.getTitle());
        tvBody.setText(post.getBody());

        // 🔹 Cambiar color si está seleccionado
        if (selectedPositions.contains(position)) {
            convertView.setBackgroundColor(0xFFBBDEFB); // azul claro
        } else {
            convertView.setBackgroundColor(0xFFFFFFFF); // blanco normal
        }

        return convertView;
    }

    public void toggleSelection(int position) {
        if (selectedPositions.contains(position)) {
            selectedPositions.remove(position);
        } else {
            selectedPositions.add(position);
        }
        notifyDataSetChanged();
    }

    public Set<Integer> getSelectedPositions() {
        return selectedPositions;
    }
}