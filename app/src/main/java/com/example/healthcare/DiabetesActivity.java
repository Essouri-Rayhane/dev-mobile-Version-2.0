package com.example.healthcare;



import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class DiabetesActivity extends AppCompatActivity {

    private EditText etPreg, etGlucose, etBP, etSkin, etInsulin, etBMI, etPedigree, etAge;
    private TextView tvResult;
    private Button btnPredict;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_diabetes); // Vérifie le nom du layout XML

        // Initialisation des vues
        etPreg = findViewById(R.id.etPregnancies);
        etGlucose = findViewById(R.id.etGlucose);
        etBP = findViewById(R.id.etBP);
        etSkin = findViewById(R.id.etSkin);
        etInsulin = findViewById(R.id.etInsulin);
        etBMI = findViewById(R.id.etBMI);
        etPedigree = findViewById(R.id.etPedigree);
        etAge = findViewById(R.id.etAge);
        btnPredict = findViewById(R.id.btnPredict);
        tvResult = findViewById(R.id.tvResult);

        btnPredict.setOnClickListener(v -> {
            try {
                // Vérification que tous les champs sont remplis
                if (isAnyFieldEmpty()) {
                    Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                    return;
                }

                JSONObject json = new JSONObject();
                json.put("pregnancies", Integer.parseInt(etPreg.getText().toString()));
                json.put("glucose", Integer.parseInt(etGlucose.getText().toString()));
                json.put("bloodPressure", Integer.parseInt(etBP.getText().toString()));
                json.put("skinThickness", Integer.parseInt(etSkin.getText().toString()));
                json.put("insulin", Integer.parseInt(etInsulin.getText().toString()));
                json.put("bmi", Float.parseFloat(etBMI.getText().toString()));
                json.put("diabetesPedigreeFunction", Float.parseFloat(etPedigree.getText().toString()));
                json.put("age", Integer.parseInt(etAge.getText().toString()));

                sendDataToServer(json);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Veuillez entrer des valeurs numériques valides", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                e.printStackTrace();
                Toast.makeText(this, "Erreur lors de la préparation des données", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private boolean isAnyFieldEmpty() {
        return etPreg.getText().toString().isEmpty() ||
                etGlucose.getText().toString().isEmpty() ||
                etBP.getText().toString().isEmpty() ||
                etSkin.getText().toString().isEmpty() ||
                etInsulin.getText().toString().isEmpty() ||
                etBMI.getText().toString().isEmpty() ||
                etPedigree.getText().toString().isEmpty() ||
                etAge.getText().toString().isEmpty();
    }

    private void sendDataToServer(JSONObject patientData) {
        new Thread(() -> {
            try {
                URL url = new URL("http://10.0.2.2:5000/predict"); // Adresse du serveur Flask
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);

                // Envoyer le JSON
                OutputStream os = conn.getOutputStream();
                os.write(patientData.toString().getBytes("UTF-8"));
                os.close();

                // Lire la réponse
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();

                JSONObject result = new JSONObject(response.toString());
                int prediction = result.getInt("prediction");
                double probability = result.getDouble("probability");

                runOnUiThread(() -> {
                    if (prediction == 1) {
                        tvResult.setText("⚠️ Risque de diabète (" + String.format("%.2f%%", probability * 100) + ")");
                    } else {
                        tvResult.setText("✅ Pas de diabète (" + String.format("%.2f%%", probability * 100) + ")");
                    }
                });

                conn.disconnect();
            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> Toast.makeText(DiabetesActivity.this,
                        "Erreur connexion au serveur", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }
}
