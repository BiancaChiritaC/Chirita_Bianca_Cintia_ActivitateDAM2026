
package com.example.myapplication;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ListaBiciclete extends AppCompatActivity {

    private ArrayList<Bicicleta> listaBiciclete;
    private AdapterBiciclete adapter;
    private ListView lstView;

    private int pozitieSelectata = -1;

    private BazaDate bazaDate;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private ActivityResultLauncher<Intent> editareLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_lista_biciclete);

        lstView = findViewById(R.id.listView);

        bazaDate = BazaDate.getInstance(getApplicationContext());

        listaBiciclete = new ArrayList<>();

        adapter = new AdapterBiciclete(this, listaBiciclete);
        lstView.setAdapter(adapter);

        editareLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {

                    if (result.getResultCode() == RESULT_OK) {
                        incarcaBiciclete();
                    }

                    pozitieSelectata = -1;
                }
        );

        incarcaBiciclete();

        lstView.setOnItemClickListener((parent, view, position, id) -> {
            pozitieSelectata = position;
            Bicicleta bicicleta = listaBiciclete.get(position);
            Intent intent = new Intent(ListaBiciclete.this, AdaugaBicicleta.class);
            intent.putExtra(AdaugaBicicleta.CHEIE_BICICLETA, bicicleta);
            intent.putExtra(AdaugaBicicleta.CHEIE_MODIFICARE, true);

            editareLauncher.launch(intent);
        });

        lstView.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    Bicicleta bicicleta = listaBiciclete.get(position);

                    executor.execute(() -> {
                        bazaDate.bicicletaDAO().delete(bicicleta);
                        runOnUiThread(() -> {
                            listaBiciclete.remove(bicicleta);
                            adapter.notifyDataSetChanged();
                            Toast.makeText(ListaBiciclete.this, "Bicicleta " + bicicleta.getMarca() + " a fost ștearsă!", Toast.LENGTH_SHORT).show();
                        });
                    });

                    return true;
                }
        );
    }

    private void incarcaBiciclete() {

        executor.execute(() -> {
            List<Bicicleta> rezultate =bazaDate.bicicletaDAO().getAllBiciclete();
            runOnUiThread(() -> {
                listaBiciclete.clear();
                listaBiciclete.addAll(rezultate);
                adapter.notifyDataSetChanged();

                if (listaBiciclete.isEmpty()) {
                    Toast.makeText(ListaBiciclete.this, "Nu există biciclete salvate!", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (bazaDate != null && adapter != null) {
            incarcaBiciclete();
        }
    }

    public void InchidereLista(View view) {
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
