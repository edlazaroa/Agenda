package com.example.agenda;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.agenda.databinding.ActivityDetallBinding;

import java.util.Calendar;
import java.util.Locale;

public class DetallActivity extends AppCompatActivity {

    public static final String EXTRA_CONTACTE = "contacte";
    public static final String EXTRA_ESBORRAR = "esborrar";

    private ActivityDetallBinding binding;
    private Contacte contacte;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityDetallBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets b = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(b.left, b.top, b.right, b.bottom);
            return insets;
        });

        contacte = IntentCompat.getSerializableExtra(getIntent(), EXTRA_CONTACTE, Contacte.class);

        if (contacte != null) {
            binding.toolbar.setTitle(R.string.editar_contacte);
            binding.etNom.setText(contacte.getNom());
            binding.etCognom.setText(contacte.getCognom());
            binding.etAdreca.setText(contacte.getAdreca());
            binding.etTelefon.setText(contacte.getTelefon());
            binding.etMail.setText(contacte.getMail());
            binding.etData.setText(contacte.getDataNaixement());
            binding.btnEsborrar.setVisibility(View.VISIBLE);
        } else {
            binding.toolbar.setTitle(R.string.nou_contacte);
            binding.btnEsborrar.setVisibility(View.GONE);
        }

        binding.etData.setOnClickListener(v -> triarData());
        binding.btnAcceptar.setOnClickListener(v -> acceptar());
        binding.btnCancelar.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
        binding.btnEsborrar.setOnClickListener(v -> confirmarEsborrar());
    }

    private void triarData() {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, any, mes, dia) ->
                binding.etData.setText(String.format(Locale.getDefault(), "%02d/%02d/%04d", dia, mes + 1, any)),
                cal.get(Calendar.YEAR) - 25, cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void acceptar() {
        String nom = binding.etNom.getText().toString().trim();
        String mail = binding.etMail.getText().toString().trim();

        if (nom.isEmpty()) {
            binding.etNom.setError(getString(R.string.error_nom));
            return;
        }
        if (!mail.isEmpty() && !Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
            binding.etMail.setError(getString(R.string.error_mail));
            return;
        }

        // Si és nou, es crea; si és existent, es modifica (conserva l'id)
        Contacte c = (contacte != null) ? contacte : new Contacte();
        c.setNom(nom);
        c.setCognom(binding.etCognom.getText().toString().trim());
        c.setAdreca(binding.etAdreca.getText().toString().trim());
        c.setTelefon(binding.etTelefon.getText().toString().trim());
        c.setMail(mail);
        c.setDataNaixement(binding.etData.getText().toString().trim());

        setResult(RESULT_OK, new Intent().putExtra(EXTRA_CONTACTE, c));
        finish();
    }

    private void confirmarEsborrar() {
        if (contacte == null) return;
        new AlertDialog.Builder(this)
                .setTitle(R.string.esborrar)
                .setMessage(getString(R.string.confirmar_esborrar, contacte.getNomComplet()))
                .setPositiveButton(R.string.si, (d, w) -> {
                    Intent data = new Intent();
                    data.putExtra(EXTRA_CONTACTE, contacte);
                    data.putExtra(EXTRA_ESBORRAR, true);
                    setResult(RESULT_OK, data);
                    finish();
                })
                .setNegativeButton(R.string.no, null)
                .show();
    }
}
