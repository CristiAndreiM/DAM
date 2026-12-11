package ro.ase.magazin_telefon;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import ro.ase.magazin_telefon.databinding.ActivityAdaugaTelefonBinding;

public class AdaugaTelefonActivity extends AppCompatActivity {
    private ActivityAdaugaTelefonBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAdaugaTelefonBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener((binding.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.btnSalveaza.setOnClickListener(v->adauga());
    }

   private void adauga() {
        String marca = binding.etMarca.getText().toString().trim();
        String model = binding.etModel.getText().toString().trim();
        double pret = Double.parseDouble(binding.etPret.getText().toString().trim());
        int stoc = Integer.parseInt(binding.etStoc.getText().toString().trim());
        boolean second = binding.cbSH.isChecked();
        if(marca.isEmpty() || model.isEmpty() || stoc < 0) {
            Toast.makeText(this, "Campurile trebuie sa fie completate, iar stocul >= 0", Toast.LENGTH_SHORT).show();
            return;
        }

        Telefon tel = new Telefon(marca, model, pret, stoc, second);

       Intent result = new Intent();
       result.putExtra("telefon", tel);
       setResult(RESULT_OK, result);
       finish();
   }
}