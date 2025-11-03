package com.example.aplicaciondospuntodos;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Button btnSingle;
    EditText editTextPostNumber;
    ArrayList<Post> postList = new ArrayList<>();
    ArrayList<Post> allPosts = new ArrayList<>(); // Lista completa
    PostAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.listViewPosts);
        btnSingle = findViewById(R.id.btnLoadSingle);
        editTextPostNumber = findViewById(R.id.editTextPostNumber);

        adapter = new PostAdapter(this, postList);
        listView.setAdapter(adapter);

        // 🔹 Cargar todos los posts al inicio
        new FetchPostsTask().execute("https://jsonplaceholder.typicode.com/posts");

        // 🔹 Detectar Enter en EditText
        editTextPostNumber.setOnEditorActionListener((TextView v, int actionId, android.view.KeyEvent event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_NULL) {
                String numStr = editTextPostNumber.getText().toString().trim();
                if (!numStr.isEmpty()) {
                    try {
                        int postId = Integer.parseInt(numStr);
                        new FetchPostsTask().execute("https://jsonplaceholder.typicode.com/posts/" + postId);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Ingrese un número válido", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    // Si el EditText está vacío, restaurar lista completa
                    postList.clear();
                    postList.addAll(allPosts);
                    adapter.notifyDataSetChanged();
                }
                return true;
            }
            return false;
        });

        // 🔹 Seleccionar/deseleccionar ítems
        listView.setOnItemClickListener((parent, view, position, id) -> adapter.toggleSelection(position));

        // 🔹 Botón para ir a pantalla de seleccionados
        btnSingle.setOnClickListener(v -> {
            ArrayList<Post> selectedPosts = new ArrayList<>();
            for (int pos : adapter.getSelectedPositions()) {
                selectedPosts.add(postList.get(pos));
            }

            if (selectedPosts.isEmpty()) {
                Toast.makeText(this, "No hay elementos seleccionados", Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(MainActivity.this, SelectedPostsActivity.class);
                intent.putExtra("selectedPosts", selectedPosts);
                startActivity(intent);
            }
        });
    }

    // 🔹 Carga de datos desde la API
    private class FetchPostsTask extends AsyncTask<String, Void, ArrayList<Post>> {
        @Override
        protected ArrayList<Post> doInBackground(String... urls) {
            ArrayList<Post> result = new ArrayList<>();
            try {
                URL url = new URL(urls[0]);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder jsonBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    jsonBuilder.append(line);
                }
                reader.close();

                String json = jsonBuilder.toString();

                if (json.trim().startsWith("[")) {
                    JSONArray jsonArray = new JSONArray(json);
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        result.add(parsePost(obj));
                    }
                } else {
                    JSONObject obj = new JSONObject(json);
                    result.add(parsePost(obj));
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
            return result;
        }

        private Post parsePost(JSONObject obj) throws Exception {
            Post post = new Post();
            java.lang.reflect.Field fieldId = Post.class.getDeclaredField("id");
            java.lang.reflect.Field fieldTitle = Post.class.getDeclaredField("title");
            java.lang.reflect.Field fieldBody = Post.class.getDeclaredField("body");
            fieldId.setAccessible(true);
            fieldTitle.setAccessible(true);
            fieldBody.setAccessible(true);

            fieldId.set(post, obj.getInt("id"));
            fieldTitle.set(post, obj.getString("title"));
            fieldBody.set(post, obj.getString("body"));
            return post;
        }

        @Override
        protected void onPostExecute(ArrayList<Post> posts) {
            postList.clear();
            postList.addAll(posts);
            adapter.notifyDataSetChanged();

            // Guardar lista completa si se cargó toda la lista
            if (posts.size() > 1) {
                allPosts.clear();
                allPosts.addAll(posts);
            }

            Toast.makeText(MainActivity.this, "Datos cargados", Toast.LENGTH_SHORT).show();
        }
    }
}