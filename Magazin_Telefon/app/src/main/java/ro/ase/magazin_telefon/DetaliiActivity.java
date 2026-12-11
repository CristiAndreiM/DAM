package ro.ase.magazin_telefon;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import ro.ase.magazin_telefon.databinding.ActivityDetaliiBinding;

public class DetaliiActivity extends AppCompatActivity {
    private ActivityDetaliiBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityDetaliiBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener((binding.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Telefon t = getIntent().getSerializableExtra("telefon", Telefon.class);
        if(t == null)
            Toast.makeText(this, "nu s-a primit telefonul", Toast.LENGTH_SHORT).show();
        else
            Toast.makeText(this, "s-a primit telefonul", Toast.LENGTH_SHORT).show();

        binding.tvMarca.setText(t.getMarca());
        binding.tvModel.setText(t.getModel());
        binding.tvPret.setText(t.getPret()+"");
        binding.tvStoc.setText(t.getStoc()+"");
        binding.cbSH.setChecked(t.isSecond()? true:false);

        binding.btnInchide.setOnClickListener(v->{
            finish();
        });
    }
}