package com.example.healthcare; // Déclaration du package — garde la structure de dossiers correspondante

// Import des classes Android utilisées dans ce service
import android.app.NotificationChannel; // Pour créer un canal de notifications (Android 8+)
import android.app.NotificationManager; // Pour afficher/gerer les notifications
import android.app.Service; // Classe de base pour les Services Android
import android.content.Intent; // Représente l'intention qui démarre le service
import android.media.MediaPlayer; // Pour lire des fichiers audio
import android.os.Build; // Pour vérifier la version d'Android au runtime
import android.os.IBinder; // Interface requise pour onBind
import androidx.annotation.Nullable; // Annotation pour indiquer que onBind peut retourner null
import androidx.core.app.NotificationCompat; // Pour construire des notifications compatibles

public class HealthAdviceService extends Service { // Déclaration de la classe qui étend Service

    private static final String CHANNEL_ID = "HealthChannel"; // Identifiant du canal de notification
    private MediaPlayer mediaPlayer; // Objet MediaPlayer pour la lecture sonore

    @Override
    public void onCreate() {
        super.onCreate(); // Appel du onCreate parent (bonnes pratiques)

        // Initialiser le MediaPlayer avec le fichier audio situé dans res/raw/medical.(mp3|wav)
        // MediaPlayer.create(context, resId) retourne un MediaPlayer prêt à démarrer.
        mediaPlayer = MediaPlayer.create(this, R.raw.medical);
        mediaPlayer.setLooping(true); // Configurer la lecture en boucle (après la fin, recommence)
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Méthode appelée quand on démarre le service via startService(intent)

        createNotificationChannel(); // Créer le canal de notification si nécessaire (Android 8+)

        // Construire une notification simple à afficher dans la barre de notifications
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("Conseil Santé") // Titre de la notification
                .setContentText("💧 Buvez 2 litres d'eau par jour pour rester hydraté !") // Texte affiché
                .setSmallIcon(R.drawable.img) // Petite icône affichée (doit être dans res/drawable)
                .setPriority(NotificationCompat.PRIORITY_HIGH); // Priorité élevée pour attirer l'attention

        // Récupérer le NotificationManager système pour publier la notification
        NotificationManager manager = getSystemService(NotificationManager.class);
        // Publier la notification avec un ID (ici 1). Si une notification avec le même ID existe, elle sera mise à jour.
        manager.notify(1, builder.build());

        //🔻🔻 Démarrer la lecture audio si ce n'est pas déjà en cours
        if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
            mediaPlayer.start(); // Lance la lecture en arrière-plan
        }

        //🔻🔻 START_STICKY indique au système de redémarrer le service si Android le tue,
        // sans ré-injecter l'intent initial. Le service redémarrera en mode "vide".
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy(); // Appel du onDestroy parent ()
        // Nettoyage : arrêter et libérer les ressources du MediaPlayer pour éviter les fuites mémoire
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop(); // Arrête la lecture si elle est en cours
            }
            mediaPlayer.release(); // Libère les ressources natives du MediaPlayer
            mediaPlayer = null; // Référence à null pour le ramasse-miettes
        }
    }

    @Nullable
    @Override
    // 🔻🔻Ce service n'est pas prévu pour être lié (bound), donc on retourne null.
    public IBinder onBind(Intent intent) {

        // Si tu voulais un service lié, il faudrait retourner un IBinder.
        return null;
    }

    // Crée un canal de notification requis sur Android 8 (API 26) et versions supérieures.
    private void createNotificationChannel() {
        // Vérifier la version d'Android : les channels n'existent que à partir d'Oreo (API 26)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Construire le canal : id, nom lisible, importance
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID, // identifiant unique du canal
                    "Consei     ls Santé", // nom lisible du canal (affiché dans les paramètres)
                    NotificationManager.IMPORTANCE_HIGH // importance (sons/visibilité)
            );
            // Récupérer le NotificationManager pour créer le canal
            NotificationManager manager = getSystemService(NotificationManager.class);
            // Créer/enregistrer le canal (si le canal existe déjà, l'appel est ignoré)
            manager.createNotificationChannel(channel);
        }
    }
}
