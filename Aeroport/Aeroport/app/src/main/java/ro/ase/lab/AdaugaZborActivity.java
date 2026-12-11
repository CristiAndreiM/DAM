package ro.ase.lab;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import ro.ase.lab.databinding.ActivityAdaugaZborBinding;

// Cerinta 2: activitatea de adaugare / editare
public class AdaugaZborActivity extends AppCompatActivity {

    public static final String EXTRA_ZBOR = "zbor";
    public static final String EXTRA_POZITIE = "pozitie";

    // Cerinta 8: SharedPreferences
    public static final String NUME_PREFS = "preferinte_zbor";
    public static final String CHEIE_COMPANIE = "ultima_companie";
    public static final String CHEIE_INTERNATIONAL = "ultimul_international";

    private ActivityAdaugaZborBinding binding;
    private Zbor zborEditat;
    private int pozitieEditare = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdaugaZborBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        zborEditat = getIntent().getSerializableExtra(EXTRA_ZBOR, Zbor.class);
        if (zborEditat != null) {
            // mod EDITARE: pre-completam campurile (cerinta 4)
            pozitieEditare = getIntent().getIntExtra(EXTRA_POZITIE, -1);
            completareCampuri(zborEditat);
        } else {
            // mod ADAUGARE: citim ultimele valori din SharedPreferences (cerinta 8)
            incarcarePreferinte();
        }

        binding.btnSalveaza.setOnClickListener(v -> salvareZbor());
    }

    private void completareCampuri(Zbor zbor) {
        binding.etCod.setText(zbor.getCod());
        binding.etDestinatie.setText(zbor.getDestinatie());
        binding.etNrLocuri.setText(String.valueOf(zbor.getNrLocuri()));
        binding.etPret.setText(String.valueOf(zbor.getPret()));
        binding.cbInternational.setChecked(zbor.isInternational());
        selectareCompanie(zbor.getCompanie());
        binding.btnSalveaza.setText(R.string.btn_actualizeaza);
    }

    private void selectareCompanie(String companie) {
        ArrayAdapter<?> adapter = (ArrayAdapter<?>) binding.spnCompanie.getAdapter();
        for (int i = 0; i < adapter.getCount(); i++) {
            if (adapter.getItem(i).toString().equals(companie)) {
                binding.spnCompanie.setSelection(i);
                return;
            }
        }
    }

    private void incarcarePreferinte() {
        SharedPreferences prefs = getSharedPreferences(NUME_PREFS, MODE_PRIVATE);
        String ultimaCompanie = prefs.getString(CHEIE_COMPANIE, null);
        boolean ultimulInternational = prefs.getBoolean(CHEIE_INTERNATIONAL, false);
        if (ultimaCompanie != null) {
            selectareCompanie(ultimaCompanie);
        }
        binding.cbInternational.setChecked(ultimulInternational);
    }

    private void salvarePreferinte(String companie, boolean international) {
        SharedPreferences prefs = getSharedPreferences(NUME_PREFS, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(CHEIE_COMPANIE, companie);
        editor.putBoolean(CHEIE_INTERNATIONAL, international);
        editor.apply();
    }

    private void salvareZbor() {
        if (!esteValid()) {
            return;
        }

        String cod = binding.etCod.getText().toString().trim();
        String destinatie = binding.etDestinatie.getText().toString().trim();
        int nrLocuri = Integer.parseInt(binding.etNrLocuri.getText().toString().trim());
        double pret = Double.parseDouble(binding.etPret.getText().toString().trim());
        String companie = binding.spnCompanie.getSelectedItem().toString();
        boolean international = binding.cbInternational.isChecked();

        Zbor zbor;
        if (zborEditat != null) {
            // editare: modificam obiectul primit, ca sa pastram id-ul din BD
            zbor = zborEditat;
            zbor.setCod(cod);
            zbor.setDestinatie(destinatie);
            zbor.setNrLocuri(nrLocuri);
            zbor.setPret(pret);
            zbor.setCompanie(companie);
            zbor.setInternational(international);
        } else {
            zbor = new Zbor(cod, destinatie, companie, nrLocuri, pret, international);
            salvarePreferinte(companie, international);
        }

        Intent intent = new Intent();
        intent.putExtra(EXTRA_ZBOR, zbor);
        intent.putExtra(EXTRA_POZITIE, pozitieEditare);
        setResult(RESULT_OK, intent);
        finish();
    }

    private boolean esteValid() {
        if (esteGol(binding.etCod) || esteGol(binding.etDestinatie)
                || esteGol(binding.etNrLocuri) || esteGol(binding.etPret)) {
            Toast.makeText(this, R.string.msg_campuri_goale, Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            int nrLocuri = Integer.parseInt(binding.etNrLocuri.getText().toString().trim());
            if (nrLocuri <= 0) {
                binding.etNrLocuri.setError(getString(R.string.err_locuri));
                Toast.makeText(this, R.string.err_locuri, Toast.LENGTH_SHORT).show();
                return false;
            }
            Double.parseDouble(binding.etPret.getText().toString().trim());
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.err_numar, Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private boolean esteGol(EditText editText) {
        if (TextUtils.isEmpty(editText.getText().toString().trim())) {
            editText.setError(getString(R.string.err_obligatoriu));
            return true;
        }
        return false;
    }
}
