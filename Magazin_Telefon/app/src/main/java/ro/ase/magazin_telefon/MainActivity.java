package ro.ase.magazin_telefon;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

import ro.ase.magazin_telefon.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "TelefoaneApp";
    private static final String urlTelefoane = "https://jsonkeeper.com/b/TVC0O";
    private ActivityMainBinding binding;
    private List<Telefon> listaTelefoane;
    private ArrayAdapter<Telefon> adapter;
    private ActivityResultLauncher<Intent> telefonLauncher = registerForActivityResult (
            new ActivityResultContracts.StartActivityForResult(), result -> {
                if(result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Telefon t = result.getData().getSerializableExtra("telefon", Telefon.class);
                    if(t != null) {
                        listaTelefoane.add(t);
                        adapter.notifyDataSetChanged();
                    }
                }
            });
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

        listaTelefoane = new ArrayList<>();
        listaTelefoane.add(new Telefon("samsung", "s7", 1000, 59, false));
        listaTelefoane.add(new Telefon("iphone", "4", 400, 20, true));
        listaTelefoane.add(new Telefon("samsung", "s26+", 5000, 28, false));

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaTelefoane);
        binding.lvTelefoane.setAdapter(adapter);

        Toast.makeText(this, "Aplicatia a pornit", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "Numarul de telefoane la pornire: " + listaTelefoane.size());

        binding.btnAdauga.setOnClickListener(v -> {
            Intent intent = new Intent(this, AdaugaTelefonActivity.class);
            telefonLauncher.launch(intent);
        });

        binding.lvTelefoane.setOnItemClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(this)
                    .setMessage("Alege optiune:")
                    .setPositiveButton("Detalii", (dialog, which) -> {
                        Telefon t = listaTelefoane.get(position);
                        Intent intent = new Intent(this, DetaliiActivity.class);
                        intent.putExtra("telefon", t);
                        startActivity(intent);
                    })
                    .setNegativeButton("Inchide", null)
                    .show();
        });

        binding.lvTelefoane.setOnItemLongClickListener((parent, view, position, id) -> {
            new AlertDialog.Builder(this)
                    .setMessage("Sigur vrei sa stergi?")
                    .setPositiveButton("Da", (dialog, which) -> {
                        listaTelefoane.remove(position);
                        adapter.notifyDataSetChanged();
                    })
                    .setNegativeButton("Nu", null)
                    .show();
                    return true;
        });

        binding.btnParsare.setOnClickListener(v -> {
            incarcareTelefoaneDinRetea();
        });

        binding.btnExport.setOnClickListener(v -> {
            scrieTelefoane();
        });

        binding.btnImport.setOnClickListener(v-> {
            citesteTelefoane();
        });

        SharedPreferences prefs = getSharedPreferences("pref", MODE_PRIVATE);
        float pretSalvat = prefs.getFloat("pret_max", -1);
        if(pretSalvat != -1)
            binding.etConfig.setText(String.valueOf(pretSalvat));

        binding.btnSavePret.setOnClickListener(v-> {
            String textIndrodus = binding.etConfig.getText().toString();
            if(!textIndrodus.isEmpty()) {
                float pret = Float.valueOf(textIndrodus);

                SharedPreferences.Editor editor = prefs.edit();
                editor.putFloat("pret_max", pret);
                editor.apply();
                Toast.makeText(this, "Pret salvat", Toast.LENGTH_SHORT).show();
            }
        });

        TelefonDAO dao = TelefonDB.getInstance(getApplicationContext()).getTelefonDAO();

        binding.btnInsert.setOnClickListener(v->{
            for(Telefon t : listaTelefoane)
                dao.insertTelefon(t);
        });

        binding.btnSelect.setOnClickListener(v -> afiseaza(dao.getTelefoane()));
        binding.btnUpdate.setOnClickListener(v->{
            int nr = dao.scadePretSecond(10);
            Toast.makeText(this, "Au fost modificate: " + nr + " campuri", Toast.LENGTH_SHORT).show();
            afiseaza(dao.getTelefoane());
        });
        binding.btnDelete.setOnClickListener(v -> {
            int nrSterse = dao.stergeTelefoaneDupaStoc(10);
            Toast.makeText(this, "Au fost sterse: " + nrSterse + " telefoane", Toast.LENGTH_SHORT).show();
            afiseaza(dao.getTelefoane());
        });
    }

    public void afiseaza(List<Telefon> result) {
        listaTelefoane.clear();
        listaTelefoane.addAll(result);
        adapter.notifyDataSetChanged();
    }
    public void incarcareTelefoaneDinRetea() {
        Thread thread = new Thread(() -> {
            HttpsManager httpsManager = new HttpsManager(urlTelefoane);
            String result = httpsManager.procesare();
            new Handler(getMainLooper()).post(()->{
                preluareTelefoaneDinJson(result);
            });
        });
        thread.start();
    }

    public void preluareTelefoaneDinJson(String json) {
        listaTelefoane.addAll(TelefonParser.parsareJSON(json));
        adapter.notifyDataSetChanged();
    }

    private void scrieTelefoane() {
        try(FileOutputStream fos = openFileOutput("fisier.txt", Context.MODE_PRIVATE);
        OutputStreamWriter writer = new OutputStreamWriter(fos)) {
            for(Telefon t : listaTelefoane) {
                if(t.getStoc() < 30)
                    writer.write(t.writeInFile() + "\n");
            }
            Toast.makeText(this, "Succes fisier", Toast.LENGTH_SHORT).show();
        }catch(IOException e) {
            Toast.makeText(this, "Eroare la fisier", Toast.LENGTH_SHORT).show();
        }
    }

    private void citesteTelefoane() {
        List<Telefon> telefoane = new ArrayList<>();

        try(FileInputStream fis = openFileInput("fisier.txt");
            BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
            String linie;
            while((linie = reader.readLine()) != null) {
                String[] parti = linie.split(", ");
                telefoane.add(new Telefon(parti[0], parti[1], Double.parseDouble(parti[2]), Integer.parseInt(parti[3]), Boolean.parseBoolean(parti[4])));
            }
            listaTelefoane.clear();
            listaTelefoane.addAll(telefoane);
            adapter.notifyDataSetChanged();
            Toast.makeText(this, "Citire completa", Toast.LENGTH_SHORT).show();
        }catch(IOException e) {
            Toast.makeText(this, "Eroare la citire", Toast.LENGTH_SHORT).show();
        }
    }
}