
package com.example.myapplication;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.room.Room;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AdaugaBicicleta extends AppCompatActivity {

    public static final String CHEIE_BICICLETA = "bicicleta";
    public static final String CHEIE_MODIFICARE = "modificare";

    private EditText etMarca;
    private RadioButton rbMunte, rbStrada, rbTeren;
    private CheckBox cbStoc;
    private Spinner spCuloare;
    private Switch swElectrica;
    private RatingBar rbRating;

    private Bicicleta editareBicicleta;

    private BazaDate bazaDeDate;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_adauga_bicicleta);

        bazaDeDate = BazaDate.getInstance(this);

        etMarca = findViewById(R.id.etMarca);
        rbMunte = findViewById(R.id.rbMunte);
        rbStrada = findViewById(R.id.rbStrada);
        rbTeren = findViewById(R.id.rbTeren);
        cbStoc = findViewById(R.id.cbStoc);
        spCuloare = findViewById(R.id.spCuloare);
        swElectrica = findViewById(R.id.swElectrica);
        rbRating = findViewById(R.id.rbRating);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.culori, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCuloare.setAdapter(adapter);

        boolean modEditare = getIntent().getBooleanExtra(CHEIE_MODIFICARE, false);

        if (modEditare) {

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                editareBicicleta = getIntent().getParcelableExtra(CHEIE_BICICLETA, Bicicleta.class);

            } else {
                editareBicicleta = getIntent().getParcelableExtra(CHEIE_BICICLETA);
            }

            if (editareBicicleta != null) {
                completareCampuri(editareBicicleta);
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                (v, insets) -> {

                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                }
        );
    }

    public void adaugaBicicleta(View view) {

        String marca = etMarca.getText().toString().trim();

        if (TextUtils.isEmpty(marca)) {
            etMarca.setError("Introduceți marca!");
            etMarca.requestFocus();
            return;
        }

        String tip;

        if (rbMunte.isChecked()) {
            tip = "Bicicleta de munte";
        } else if (rbStrada.isChecked()) {
            tip = "Bicicleta pentru strada";
        } else if (rbTeren.isChecked()) {
            tip = "Bicicleta de teren";
        } else {
            rbMunte.setError(null);
            Toast.makeText(this, "Selectați tipul bicicletei!", Toast.LENGTH_SHORT).show();
            return;
        }

        String culoare = spCuloare.getSelectedItem().toString();
        Bicicleta bicicleta = new Bicicleta(marca, tip, cbStoc.isChecked(), culoare, swElectrica.isChecked(), rbRating.getRating());

        if (editareBicicleta != null) {
            bicicleta.setId(editareBicicleta.getId());
        }

        executor.execute(() -> {

            try {

                if (editareBicicleta != null) {
                    bazaDeDate.bicicletaDAO().update(bicicleta);

                } else {
                    long id = bazaDeDate.bicicletaDAO().insert(bicicleta);
                    bicicleta.setId((int) id);
                }

                handler.post(() -> {

                    Intent rezultat = new Intent();

                    rezultat.putExtra(CHEIE_BICICLETA, bicicleta);
                    setResult(RESULT_OK, rezultat);

                    String mesaj = editareBicicleta != null ? "Bicicleta a fost modificată!" : "Bicicleta a fost salvată!";
                    Toast.makeText(AdaugaBicicleta.this, mesaj, Toast.LENGTH_SHORT).show();

                    finish();
                });

            } catch (Exception e) {
                handler.post(() -> Toast.makeText(AdaugaBicicleta.this, "Eroare la salvarea bicicletei: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        });
    }

    private void completareCampuri(Bicicleta bicicleta) {

        etMarca.setText(bicicleta.getMarca());
        if ("Bicicleta de munte".equals(bicicleta.getTip())) {
            rbMunte.setChecked(true);
        } else if ("Bicicleta pentru strada".equals(bicicleta.getTip())) {
            rbStrada.setChecked(true);
        } else {
            rbTeren.setChecked(true);
        }

        cbStoc.setChecked(bicicleta.isInStoc());

        int pozitie = ((ArrayAdapter) spCuloare.getAdapter()).getPosition(bicicleta.getCuloare());
        if (pozitie >= 0) {
            spCuloare.setSelection(pozitie);
        }

        swElectrica.setChecked(bicicleta.isEsteElectrica());
        rbRating.setRating(bicicleta.getRating());
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown();
    }
}
