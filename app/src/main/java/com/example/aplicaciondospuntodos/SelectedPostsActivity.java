package com.example.aplicaciondospuntodos;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import java.util.ArrayList;

public class SelectedPostsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_selected_posts);

        ListView listView = findViewById(R.id.listViewSelected);
        Button btnBack = findViewById(R.id.btnBack);

        ArrayList<Post> selectedPosts = (ArrayList<Post>) getIntent().getSerializableExtra("selectedPosts");

        ArrayAdapter<Post> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, selectedPosts);
        listView.setAdapter(adapter);

        btnBack.setOnClickListener(v -> finish());
    }
}