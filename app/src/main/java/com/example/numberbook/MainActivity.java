package com.example.numberbook;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.View;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activité principale de l'application NumberBook.
 *
 * Fonctionnalités :
 * 1. Chargement des contacts du téléphone via ContentResolver
 * 2. Affichage dans un RecyclerView (thème System Dashboard)
 * 3. Synchronisation vers le backend PHP via Retrofit
 * 4. Recherche distante par nom ou numéro de téléphone
 */
public class MainActivity extends AppCompatActivity {

    private MaterialButton btnLoadContacts, btnSyncContacts, btnSearch;
    private TextInputEditText etKeyword;
    private RecyclerView recyclerViewContacts;
    private TextView tvCount;
    private View rootView;

    private ContactAdapter adapter;
    private List<Contact> contactList = new ArrayList<>();
    private ContactApi contactApi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Références aux vues
        rootView             = findViewById(android.R.id.content);
        btnLoadContacts      = findViewById(R.id.btnLoadContacts);
        btnSyncContacts      = findViewById(R.id.btnSyncContacts);
        btnSearch            = findViewById(R.id.btnSearch);
        etKeyword            = findViewById(R.id.etKeyword);
        recyclerViewContacts = findViewById(R.id.recyclerViewContacts);
        tvCount              = findViewById(R.id.tvCount);

        // Initialisation du RecyclerView
        recyclerViewContacts.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ContactAdapter(contactList);
        recyclerViewContacts.setAdapter(adapter);

        // Initialisation de l'API Retrofit
        contactApi = RetrofitClient.getClient().create(ContactApi.class);

        // Listeners
        btnLoadContacts.setOnClickListener(v -> checkPermissionAndLoadContacts());
        btnSyncContacts.setOnClickListener(v -> syncContactsToServer());
        btnSearch.setOnClickListener(v -> searchContacts());
    }

    // =========================================================================
    // Snackbar stylisée (remplace les Toast)
    // =========================================================================

    private void showSnackbar(String message, boolean isSuccess) {
        Snackbar snack = Snackbar.make(rootView, message, Snackbar.LENGTH_LONG);
        int bgColor = isSuccess
                ? getResources().getColor(R.color.colorAccent, null)
                : getResources().getColor(R.color.colorError, null);
        int txtColor = isSuccess
                ? getResources().getColor(R.color.colorBackground, null)
                : getResources().getColor(R.color.white, null);
        snack.getView().setBackgroundColor(bgColor);
        snack.setTextColor(txtColor);
        snack.show();
    }

    // =========================================================================
    // Gestion de la permission READ_CONTACTS
    // =========================================================================

    private void checkPermissionAndLoadContacts() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            loadContacts();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_CONTACTS);
        }
    }

    /**
     * Launcher moderne (ActivityResult API) pour demander la permission.
     * Doit être déclaré avant onCreate() ou dans onCreate().
     */
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestPermission(),
                    isGranted -> {
                        if (isGranted) {
                            loadContacts();
                        } else {
                            showSnackbar("❌ Permission contacts refusée", false);
                        }
                    }
            );

    // =========================================================================
    // Chargement des contacts depuis le téléphone
    // =========================================================================

    /**
     * Lit les contacts du téléphone via ContentResolver.
     *
     * ContentResolver.query() interroge le ContentProvider des contacts Android.
     * ContactsContract.CommonDataKinds.Phone.CONTENT_URI donne accès
     * aux contacts ayant au moins un numéro de téléphone.
     * Le Cursor parcourt les lignes comme un ResultSet SQL.
     */
    private void loadContacts() {
        contactList.clear();

        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null,   // projection null = toutes les colonnes
                null,   // selection null = pas de filtre WHERE
                null,   // selectionArgs null
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
                String phone = cursor.getString(
                        cursor.getColumnIndexOrThrow(
                                ContactsContract.CommonDataKinds.Phone.NUMBER));
                contactList.add(new Contact(name, phone));
            }
            cursor.close(); // Libérer les ressources du Cursor
        }

        adapter.updateData(contactList);
        updateCounter(contactList.size());
        showSnackbar("✅ " + contactList.size() + " contact(s) chargé(s)", true);
    }

    // =========================================================================
    // Synchronisation vers le serveur
    // =========================================================================

    /**
     * Envoie chaque contact de la liste vers le backend via Retrofit.
     *
     * Utilise enqueue() pour exécuter les appels de façon asynchrone
     * (non bloquant sur le thread UI).
     * AtomicInteger garantit un comptage thread-safe.
     */
    private void syncContactsToServer() {
        if (contactList.isEmpty()) {
            showSnackbar("⚠️ Aucun contact à synchroniser. Charger d'abord.", false);
            return;
        }

        int total = contactList.size();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount   = new AtomicInteger(0);

        showSnackbar("⬆️ Synchronisation de " + total + " contact(s)...", true);

        for (Contact contact : contactList) {
            contactApi.insertContact(contact).enqueue(new Callback<ApiResponse>() {
                @Override
                public void onResponse(@NonNull Call<ApiResponse> call,
                                       @NonNull Response<ApiResponse> response) {
                    if (response.isSuccessful() && response.body() != null
                            && response.body().isSuccess()) {
                        successCount.incrementAndGet();
                    } else {
                        errorCount.incrementAndGet();
                    }
                    checkSyncDone(total, successCount.get(), errorCount.get());
                }

                @Override
                public void onFailure(@NonNull Call<ApiResponse> call,
                                      @NonNull Throwable t) {
                    errorCount.incrementAndGet();
                    checkSyncDone(total, successCount.get(), errorCount.get());
                }
            });
        }
    }

    /** Affiche le bilan de synchronisation quand tous les appels sont terminés */
    private void checkSyncDone(int total, int success, int errors) {
        if (success + errors == total) {
            runOnUiThread(() ->
                    showSnackbar(
                            "Sync terminée : ✅ " + success + " insérés | ⚠️ " + errors + " ignorés",
                            success > 0
                    )
            );
        }
    }

    // =========================================================================
    // Recherche distante
    // =========================================================================

    /**
     * Envoie une requête de recherche au backend et affiche les résultats.
     * L'URL générée : searchContact.php?keyword={keyword}
     */
    private void searchContacts() {
        if (etKeyword == null || etKeyword.getText() == null) return;

        String keyword = etKeyword.getText().toString().trim();

        if (keyword.isEmpty()) {
            showSnackbar("⚠️ Saisir un nom ou un numéro à rechercher", false);
            return;
        }

        contactApi.searchContacts(keyword).enqueue(new Callback<List<Contact>>() {
            @Override
            public void onResponse(@NonNull Call<List<Contact>> call,
                                   @NonNull Response<List<Contact>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Contact> results = response.body();
                    adapter.updateData(results);
                    updateCounter(results.size());
                    showSnackbar(
                            results.isEmpty()
                                    ? "🔍 Aucun résultat pour \"" + keyword + "\""
                                    : "🔍 " + results.size() + " résultat(s) trouvé(s)",
                            !results.isEmpty()
                    );
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Contact>> call,
                                  @NonNull Throwable t) {
                showSnackbar("❌ Erreur réseau — vérifier la connexion ou l'IP du serveur", false);
            }
        });
    }

    // =========================================================================
    // Helpers UI
    // =========================================================================

    private void updateCounter(int count) {
        tvCount.setText("— " + count + " contact(s) —");
    }
}