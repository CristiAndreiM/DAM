package ro.ase.lab;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import ro.ase.lab.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "ZboruriApp";
    // Cerinta 6: inlocuieste cu link-ul TAU de pe jsonkeeper (vezi README)
    private static final String URL_ZBORURI = "https://www.jsonkeeper.com/b/CODUL_TAU";
    private static final String NUME_FISIER = "zboruri.txt";

    private ActivityMainBinding binding;

    // lista completa (sursa de adevar) + lista afisata (poate fi filtrata)
    private final List<Zbor> zboruri = new ArrayList<>();
    private final List<Zbor> zboruriAfisate = new ArrayList<>();
    private ArrayAdapter<Zbor> adapter;

    private ActivityResultLauncher<Intent> zborLauncher;
    private ZborDAO zborDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        zborDAO = ZborDB.getInstance(getApplicationContext()).getZborDAO();

        initLista();
        initLauncher();
        initButoane();

        // Cerinta 1: Toast + Logcat (filtreaza in Logcat dupa tag:ZboruriApp)
        Toast.makeText(this, R.string.msg_pornire, Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Numar zboruri la pornire: " + zboruri.size());
    }

    // ---------------- Cerinta 1 + 3: lista + ArrayAdapter (adapter generic) ----------------
    private void initLista() {
        zboruri.add(new Zbor("RO301", "Paris", "TAROM", 180, 650.5, true));
        zboruri.add(new Zbor("W6123", "Cluj", "Wizz Air", 120, 199.99, false));
        zboruri.add(new Zbor("LH1421", "Munchen", "Lufthansa", 150, 540.0, true));

        zboruriAfisate.addAll(zboruri);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, zboruriAfisate);
        binding.lvZboruri.setAdapter(adapter);

        // Cerinta 4: click -> AlertDialog cu detalii
        binding.lvZboruri.setOnItemClickListener((parent, view, position, id) ->
                afisareDialogDetalii(zboruriAfisate.get(position)));

        // Cerinta 4: long click -> confirmare stergere
        binding.lvZboruri.setOnItemLongClickListener((parent, view, position, id) -> {
            afisareDialogStergere(zboruriAfisate.get(position));
            return true; // true = evenimentul a fost consumat, nu se mai declanseaza si click-ul
        });
    }

    // refacem lista afisata din lista completa
    private void reimprospatare() {
        zboruriAfisate.clear();
        zboruriAfisate.addAll(zboruri);
        adapter.notifyDataSetChanged();
    }

    // ---------------- Cerinta 2 + 4: ActivityResultLauncher (adaugare + editare) ----------------
    private void initLauncher() {
        zborLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                        return;
                    }
                    Zbor zbor = result.getData().getSerializableExtra(AdaugaZborActivity.EXTRA_ZBOR, Zbor.class);
                    int pozitie = result.getData().getIntExtra(AdaugaZborActivity.EXTRA_POZITIE, -1);
                    if (zbor == null) {
                        return;
                    }
                    if (pozitie == -1) {
                        zboruri.add(zbor);
                        Toast.makeText(this, R.string.msg_adaugat, Toast.LENGTH_SHORT).show();
                    } else {
                        zboruri.set(pozitie, zbor);
                        // daca zborul e deja in BD, il actualizam si acolo (@Update)
                        if (zbor.getId() != null) {
                            zborDAO.updateZbor(zbor);
                        }
                        Toast.makeText(this, R.string.msg_actualizat, Toast.LENGTH_SHORT).show();
                    }
                    Log.d(TAG, "Zbor salvat: " + zbor);
                    reimprospatare();
                });
    }

    private void deschidereAdaugare() {
        // intent explicit + launcher.launch() -> asteptam rezultat
        Intent intent = new Intent(this, AdaugaZborActivity.class);
        zborLauncher.launch(intent);
    }

    private void deschidereEditare(Zbor zbor) {
        Intent intent = new Intent(this, AdaugaZborActivity.class);
        intent.putExtra(AdaugaZborActivity.EXTRA_ZBOR, zbor);
        // trimitem pozitia din lista COMPLETA, ca sa stim ce element inlocuim
        intent.putExtra(AdaugaZborActivity.EXTRA_POZITIE, zboruri.indexOf(zbor));
        zborLauncher.launch(intent);
    }

    // ---------------- Cerinta 4: AlertDialog-uri ----------------
    private void afisareDialogDetalii(Zbor zbor) {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.dlg_detalii_titlu, zbor.getCod()))
                .setMessage(zbor.toString())
                .setPositiveButton(R.string.btn_detalii, (dialog, which) -> {
                    // intent explicit + startActivity() -> NU asteptam rezultat
                    Intent intent = new Intent(this, DetaliiZborActivity.class);
                    intent.putExtra(AdaugaZborActivity.EXTRA_ZBOR, zbor);
                    startActivity(intent);
                })
                .setNeutralButton(R.string.btn_editeaza, (dialog, which) -> deschidereEditare(zbor))
                .setNegativeButton(R.string.btn_inchide, null)
                .show();
    }

    private void afisareDialogStergere(Zbor zbor) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dlg_stergere_titlu)
                .setMessage(getString(R.string.dlg_stergere_mesaj, zbor.getCod()))
                .setPositiveButton(R.string.da, (dialog, which) -> {
                    zboruri.remove(zbor);
                    zboruriAfisate.remove(zbor);
                    // daca zborul e salvat in BD, il stergem si de acolo (@Delete)
                    if (zbor.getId() != null) {
                        zborDAO.deleteZbor(zbor);
                    }
                    adapter.notifyDataSetChanged();
                    Log.d(TAG, "Zbor sters: " + zbor.getCod());
                    Toast.makeText(this, R.string.msg_sters, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.nu, null)
                .show();
    }

    // ---------------- Butoane ----------------
    private void initButoane() {
        binding.btnAdauga.setOnClickListener(v -> deschidereAdaugare());

        // Cerinta 5
        binding.btnSorteaza.setOnClickListener(v -> sortareDupaPret());
        binding.btnFiltreaza.setOnClickListener(v -> filtrareDupaCompanie());
        binding.btnToate.setOnClickListener(v -> reimprospatare());

        // Cerinta 6
        binding.btnJson.setOnClickListener(v -> incarcareJson());

        // Cerinta 7
        binding.btnSalveazaBd.setOnClickListener(v -> salvareInBd());
        binding.btnToateBd.setOnClickListener(v -> afisareDinBd(zborDAO.getZboruri()));
        binding.btnPretMax.setOnClickListener(v -> selectPretMaxim());
        binding.btnMajorare.setOnClickListener(v -> majorarePret());
        binding.btnStergeLocuri.setOnClickListener(v -> stergereLocuriSub());

        // Cerinta 8
        binding.btnExport.setOnClickListener(v -> scriereFisier());
        binding.btnImport.setOnClickListener(v -> citireFisier());
    }

    // ---------------- Cerinta 5: sortare + filtrare ----------------
    private void sortareDupaPret() {
        zboruri.sort(Comparator.comparingDouble(Zbor::getPret));
        zboruriAfisate.sort(Comparator.comparingDouble(Zbor::getPret));
        adapter.notifyDataSetChanged();
        Log.d(TAG, "Lista sortata dupa pret");
    }

    private void filtrareDupaCompanie() {
        String companie = binding.spnFiltruCompanie.getSelectedItem().toString();
        zboruriAfisate.clear();
        for (Zbor z : zboruri) {
            if (z.getCompanie().equals(companie)) {
                zboruriAfisate.add(z);
            }
        }
        adapter.notifyDataSetChanged();
        Toast.makeText(this, getString(R.string.msg_filtrare, zboruriAfisate.size(), companie),
                Toast.LENGTH_SHORT).show();
    }

    // ---------------- Cerinta 6: JSON de pe jsonkeeper ----------------
    private void incarcareJson() {
        Thread thread = new Thread(() -> {
            try {
                HttpsManager httpsManager = new HttpsManager(URL_ZBORURI);
                String rezultat = httpsManager.procesare();
                // inapoi pe main thread ca sa modificam interfata
                new Handler(getMainLooper()).post(() -> preluareDinJson(rezultat));
            } catch (RuntimeException e) {
                Log.e(TAG, "Eroare la descarcare JSON", e);
                new Handler(getMainLooper()).post(() ->
                        Toast.makeText(this, R.string.err_retea, Toast.LENGTH_LONG).show());
            }
        });
        thread.start();
    }

    private void preluareDinJson(String json) {
        try {
            binding.tvAeroport.setText(getString(R.string.format_aeroport, ZborParser.parsareAeroport(json)));
            List<Zbor> zboruriJson = ZborParser.parsareJson(json);
            zboruri.addAll(zboruriJson);
            reimprospatare();
            Log.d(TAG, "Zboruri preluate din JSON: " + zboruriJson.size());
        } catch (JSONException e) {
            Log.e(TAG, "Eroare la parsare JSON", e);
            Toast.makeText(this, R.string.err_json, Toast.LENGTH_LONG).show();
        }
    }

    // ---------------- Cerinta 7: Room ----------------
    private void salvareInBd() {
        int inserate = 0;
        for (Zbor z : zboruri) {
            if (z.getId() == null) { // inseram doar ce nu e deja in BD
                z.setId(zborDAO.insertZbor(z));
                inserate++;
            }
        }
        Toast.makeText(this, getString(R.string.msg_inserate, inserate), Toast.LENGTH_SHORT).show();
    }

    private void afisareDinBd(List<Zbor> rezultat) {
        zboruri.clear();
        zboruri.addAll(rezultat);
        reimprospatare();
        Log.d(TAG, "Zboruri din BD: " + rezultat.size());
    }

    private void selectPretMaxim() {
        Double pretMax = citireValoare();
        if (pretMax == null) {
            return;
        }
        List<Zbor> rezultat = zborDAO.getZboruriMaiIeftineDe(pretMax);
        afisareDinBd(rezultat);
        Toast.makeText(this, getString(R.string.msg_select, rezultat.size()), Toast.LENGTH_SHORT).show();
    }

    private void majorarePret() {
        Double procent = citireValoare();
        if (procent == null) {
            return;
        }
        // compania se ia din acelasi Spinner folosit la filtrare
        String companie = binding.spnFiltruCompanie.getSelectedItem().toString();
        int modificate = zborDAO.majorarePret(procent, companie);
        afisareDinBd(zborDAO.getZboruri());
        Toast.makeText(this, getString(R.string.msg_update, modificate), Toast.LENGTH_SHORT).show();
    }

    private void stergereLocuriSub() {
        Double n = citireValoare();
        if (n == null) {
            return;
        }
        int sterse = zborDAO.deleteZboruriCuLocuriSub(n.intValue());
        afisareDinBd(zborDAO.getZboruri());
        Toast.makeText(this, getString(R.string.msg_delete, sterse), Toast.LENGTH_SHORT).show();
    }

    // citeste valoarea din EditText-ul de la sectiunea Room
    private Double citireValoare() {
        String text = binding.etValoare.getText().toString().trim();
        if (TextUtils.isEmpty(text)) {
            binding.etValoare.setError(getString(R.string.err_obligatoriu));
            return null;
        }
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            binding.etValoare.setError(getString(R.string.err_numar));
            return null;
        }
    }

    // ---------------- Cerinta 8: fisier txt ----------------
    private void scriereFisier() {
        int scrise = 0;
        try (FileOutputStream fos = openFileOutput(NUME_FISIER, Context.MODE_PRIVATE);
             OutputStreamWriter writer = new OutputStreamWriter(fos)) {
            for (Zbor z : zboruri) {
                if (z.isInternational()) {
                    writer.write(z.scrieInFisier() + "\n");
                    scrise++;
                }
            }
            Toast.makeText(this, getString(R.string.msg_export, scrise), Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Log.e(TAG, "Eroare la scriere fisier", e);
            Toast.makeText(this, R.string.err_scriere, Toast.LENGTH_SHORT).show();
        }
    }

    private void citireFisier() {
        StringBuilder continut = new StringBuilder();
        try (FileInputStream fis = openFileInput(NUME_FISIER);
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
            String linie;
            while ((linie = reader.readLine()) != null) {
                String[] parti = linie.split(",");
                // cod,destinatie,companie,pret
                continut.append(parti[0]).append(" -> ").append(parti[1])
                        .append(" (").append(parti[2]).append("), ")
                        .append(parti[3]).append(" lei\n");
            }
        } catch (IOException e) {
            Toast.makeText(this, R.string.err_citire, Toast.LENGTH_SHORT).show();
            return;
        }

        new AlertDialog.Builder(this)
                .setTitle(NUME_FISIER)
                .setMessage(continut.length() == 0 ? getString(R.string.msg_fisier_gol) : continut.toString())
                .setPositiveButton(R.string.btn_inchide, null)
                .show();
    }
}
