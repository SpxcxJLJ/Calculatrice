package com.example.calculatorjlj;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;

public class Historique extends AppCompatActivity {

    RecyclerView recyclerHistory;
    Button btnSort, btnBack, btnClearAll;

    ArrayList<String> history = new ArrayList<>();
    Historiqueperso adapter;

    String email;
    boolean sortAscending = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_historique);

        email = getIntent().getStringExtra("email");

        recyclerHistory = findViewById(R.id.recyclerHistory);
        btnSort = findViewById(R.id.btnSort);
        btnBack = findViewById(R.id.btnBack);
        btnClearAll = findViewById(R.id.btnClearAll);

        recyclerHistory.setLayoutManager(new LinearLayoutManager(this));

        loadHistory();

        adapter = new Historiqueperso(history);
        recyclerHistory.setAdapter(adapter);

        btnSort.setOnClickListener(v -> sortHistory());
        btnBack.setOnClickListener(v -> finish());

        btnClearAll.setOnClickListener(v -> {
            history.clear();
            saveHistory();
            adapter.notifyDataSetChanged();
        });

        enableSwipeToDelete();
    }

    private void enableSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(0,
                ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {

            @Override
            public boolean onMove(RecyclerView rv, RecyclerView.ViewHolder vh, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder vh, int direction) {
                int position = vh.getAdapterPosition();

                vh.itemView.animate().alpha(0).setDuration(300).withEndAction(() -> {
                    history.remove(position);
                    adapter.notifyItemRemoved(position);
                    saveHistory();
                    vh.itemView.setAlpha(1);
                });
            }
        };

        ItemTouchHelper helper = new ItemTouchHelper(callback);
        helper.attachToRecyclerView(recyclerHistory);
    }

    private void loadHistory() {
        try {
            String filename = "history_" + email + ".json";
            BufferedReader reader = new BufferedReader(new InputStreamReader(openFileInput(filename)));

            StringBuilder sb = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }

            reader.close();

            JSONArray array = new JSONArray(sb.toString());

            for (int i = 0; i < array.length(); i++) {
                JSONObject obj = array.getJSONObject(i);
                String calc = obj.getString("calc");
                String date = obj.getString("date");
                history.add(calc + " • " + date);
            }

        } catch (Exception e) {
            Toast.makeText(this, "Aucun historique", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveHistory() {
        try {
            String filename = "history_" + email + ".json";

            JSONArray array = new JSONArray();

            for (String entry : history) {
                String[] parts = entry.split("•");

                JSONObject obj = new JSONObject();
                obj.put("calc", parts[0].trim());
                obj.put("date", parts[1].trim());

                array.put(obj);
            }

            FileOutputStream fos = openFileOutput(filename, MODE_PRIVATE);
            fos.write(array.toString().getBytes());
            fos.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void sortHistory() {
        sortAscending = !sortAscending;

        if (sortAscending)
            Collections.sort(history);
        else
            Collections.sort(history, Collections.reverseOrder());

        adapter.notifyDataSetChanged();
    }
}
