package com.example.agenda;

import android.content.ActivityNotFoundException;
import android.content.Intent;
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

    private ActivityMainBinding binding;
    private AgendaDB db;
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
                    db.esborrar(rebut.getId());
                } else {
                    boolean existeix = false;
                    for (Contacte c : contactes) {
                        if (c.getId() == rebut.getId()) {
                            existeix = true;
                            break;
                        }
                    }
                    if (existeix) {
                        db.actualitzar(rebut);
                    } else {
                        db.inserir(rebut);
                    }
                }
                carregarIRefrescar();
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

        db = new AgendaDB(this);
        contactes.addAll(db.obtenirTots());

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

    private void carregarIRefrescar() {
        contactes.clear();
        contactes.addAll(db.obtenirTots());
        adapter.notifyDataSetChanged();
    }

    private void confirmarEsborrar(Contacte c) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.esborrar)
                .setMessage(getString(R.string.confirmar_esborrar, c.getNomComplet()))
                .setPositiveButton(R.string.si, (d, w) -> {
                    db.esborrar(c.getId());
                    carregarIRefrescar();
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