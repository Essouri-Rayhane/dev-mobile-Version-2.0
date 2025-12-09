package com.example.healthcare;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

public class ResultatActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultat);

        TextView tvMessage = findViewById(R.id.tvMessageResultat);
        Button btnRetour = findViewById(R.id.btRetour);

        // 🔹 Calcul du résultat
        Bundle extras = getIntent().getExtras();
        String message = "";


        if (extras != null) {
            String type = extras.getString("type");

            if ("diagnostic".equals(type)) {
                String symptome = extras.getString("symptome", "").toLowerCase();
                switch (symptome) {
                    case "fièvre":
                        message = "Prenez votre température et buvez beaucoup d’eau.";
                        break;
                    case "toux":
                        message = "Consultez un médecin si cela dure plus de 3 jours.";
                        break;
                    case "maux de tête":
                        message = "Reposez-vous et évitez les écrans.";
                        break;
                    default:
                        message = "Symptôme non reconnu. Consultez un professionnel.";
                        break;
                }
            } else if ("imc".equals(type)) {
                try {
                    double taille = Double.parseDouble(extras.getString("taille"));
                    double poids = Double.parseDouble(extras.getString("poids"));
                    double imc = poids / (taille * taille);

                    if (imc < 18.5)
                        message = "IMC = " + String.format("%.2f", imc) + " ➜ Insuffisance pondérale";
                    else if (imc < 25)
                        message = "IMC = " + String.format("%.2f", imc) + " ➜ Poids normal";
                    else
                        message = "IMC = " + String.format("%.2f", imc) + " ➜ Surpoids";

                } catch (NumberFormatException e) {
                    message = "Erreur : taille ou poids invalide.";
                }
            }
        }

// Affichage + retour
        tvMessage.setText(message);

        String finalMessage = message;
        btnRetour.setOnClickListener(v -> {
            Intent dataIntent = new Intent();
            Bundle retourBundle = new Bundle();
            retourBundle.putString("resultat", finalMessage);
            dataIntent.putExtras(retourBundle); // ✅ Retour via Bundle
            setResult(Activity.RESULT_OK, dataIntent);
            finish();
        });

    }
}
