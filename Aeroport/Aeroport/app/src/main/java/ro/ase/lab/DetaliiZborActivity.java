package ro.ase.lab;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import ro.ase.lab.databinding.ActivityDetaliiZborBinding;

// Cerinta 4: activitate deschisa cu startActivity() (fara rezultat inapoi)
public class DetaliiZborActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityDetaliiZborBinding binding = ActivityDetaliiZborBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        Zbor zbor = getIntent().getSerializableExtra(AdaugaZborActivity.EXTRA_ZBOR, Zbor.class);
        if (zbor != null) {
            binding.tvDetalii.setText(getString(R.string.format_detalii,
                    zbor.getCod(),
                    zbor.getDestinatie(),
                    zbor.getCompanie(),
                    zbor.getNrLocuri(),
                    zbor.getPret(),
                    zbor.isInternational() ? getString(R.string.da) : getString(R.string.nu)));
        }

        binding.btnInapoi.setOnClickListener(v -> finish());
    }
}
