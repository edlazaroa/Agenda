package com.example.agenda;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.agenda.databinding.ActivityMainBinding;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String CLAU = "contactes";

    private ActivityMainBinding binding;
    private final List<Contacte> contactes = new ArrayList<>();
    private ContacteAdapter adapter;

    private final ActivityResultLauncher<Intent> detallLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) return;

                Intent data = result.getData();
                Contacte rebut = IntentCompat.getSerializableExtra(
                        data, DetallActivity.EXTRA_CONTACTE, Contacte.class);
                if (rebut == null) return;

                if (data.getBooleanExtra(DetallActivity.EXTRA_ESBORRAR, false)) {
                    contactes.removeIf(c -> c.getId() == rebut.getId());
                } else {
                    int index = -1;
                    for (int i = 0; i < contactes.size(); i++) {
                        if (contactes.get(i).getId() == rebut.getId()) {
                            index = i;
                            break;
                        }
                    }
                    if (index >= 0) contactes.set(index, rebut);
                    else contactes.add(rebut);
                }
                guardarIRefrescar();
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        contactes.addAll(Contacte.llistaDeJson(prefs().getString(CLAU, null)));

        adapter = new ContacteAdapter(this, contactes,
                this::trucar,
                this::enviarMail,
                this::confirmarEsborrar);
        binding.lvContactes.setAdapter(adapter);
        binding.lvContactes.setEmptyView(binding.tvBuit);

        binding.lvContactes.setOnItemClickListener((parent, view, position, id) ->
                obrirDetall(contactes.get(position)));

        binding.btnAfegir.setOnClickListener(v -> obrirDetall(null));
    }

    private void obrirDetall(Contacte contacte) {
        Intent intent = new Intent(this, DetallActivity.class);
        if (contacte != null) intent.putExtra(DetallActivity.EXTRA_CONTACTE, contacte);
        detallLauncher.launch(intent);
    }

    private SharedPreferences prefs() {
        return getSharedPreferences("agenda", MODE_PRIVATE);
    }

    private void guardarIRefrescar() {
        prefs().edit().putString(CLAU, Contacte.llistaAJson(contactes)).apply();
        adapter.notifyDataSetChanged();
    }

    private void confirmarEsborrar(Contacte c) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.esborrar)
                .setMessage(getString(R.string.confirmar_esborrar, c.getNomComplet()))
                .setPositiveButton(R.string.si, (d, w) -> {
                    contactes.remove(c);
                    guardarIRefrescar();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }

    private void trucar(Contacte c) {
        llancar(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + c.getTelefon())));
    }

    private void enviarMail(Contacte c) {
        Intent intent = new Intent(Intent.ACTION_SENDTO);
        intent.setData(Uri.parse("mailto:"));
        intent.putExtra(Intent.EXTRA_EMAIL, new String[]{c.getMail()});
        llancar(intent);
    }

    private void llancar(Intent intent) {
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.cap_app, Toast.LENGTH_SHORT).show();
        }
    }
}
