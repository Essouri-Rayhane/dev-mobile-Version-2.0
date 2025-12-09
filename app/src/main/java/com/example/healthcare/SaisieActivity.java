package com.example.healthcare;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class SaisieActivity extends Activity {

    private EditText etSymptome, etTaille, etPoids;
    private TextView tvResultat;
    private Button btnDiagnostic, btnImc;

    private final int CODE_DIAG = 1;
    private final int CODE_IMC = 2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saisie);

        etSymptome = findViewById(R.id.etSymptome);
        etTaille = findViewById(R.id.etTaille);
        etPoids = findViewById(R.id.etPoids);
        tvResultat = findViewById(R.id.tResultat);
        btnDiagnostic = findViewById(R.id.btnDiagnostic);
        btnImc = findViewById(R.id.btnImc);

        // Diagnostic automatique
        btnDiagnostic.setOnClickListener(v -> {
            String symptome = etSymptome.getText().toString();
            if (symptome.isEmpty()) {
                Toast.makeText(this, "Veuillez saisir un symptôme", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, ResultatActivity.class);

            // 🔹 Création du Bundle
            Bundle bundle = new Bundle();
            bundle.putString("type", "diagnostic");
            bundle.putString("symptome", symptome);

            // 🔹 Attacher le Bundle à l'Intent
            intent.putExtras(bundle);

            startActivityForResult(intent, CODE_DIAG);
        });

        btnImc.setOnClickListener(v -> {
            String tailleStr = etTaille.getText().toString();
            String poidsStr = etPoids.getText().toString();
            if (tailleStr.isEmpty() || poidsStr.isEmpty()) {
                Toast.makeText(this, "Veuillez saisir taille et poids", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(this, ResultatActivity.class);

            // 🔹 Création du Bundle
            Bundle bundle = new Bundle();
            bundle.putString("type", "imc");
            bundle.putString("taille", tailleStr);
            bundle.putString("poids", poidsStr);

            // 🔹 Attacher le Bundle à l'Intent
            intent.putExtras(bundle);

            startActivityForResult(intent, CODE_IMC);
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK && data != null) {
            String resultat = data.getStringExtra("resultat");
            tvResultat.setText(resultat);
        }
    }
}
