package com.example.agenda;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.agenda.databinding.ItemContacteBinding;

import java.util.List;
import java.util.function.Consumer;

public class ContacteAdapter extends ArrayAdapter<Contacte> {

    private final List<Contacte> contactes;
    private final Consumer<Contacte> onTrucar;
    private final Consumer<Contacte> onMail;
    private final Consumer<Contacte> onEsborrar;

    public ContacteAdapter(Context context, List<Contacte> contactes,
                           Consumer<Contacte> onTrucar,
                           Consumer<Contacte> onMail,
                           Consumer<Contacte> onEsborrar) {
        super(context, 0, contactes);
        this.contactes = contactes;
        this.onTrucar = onTrucar;
        this.onMail = onMail;
        this.onEsborrar = onEsborrar;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ItemContacteBinding binding;
        View view;

        if (convertView == null) {
            // "Inflem" el layout de la fila
            binding = ItemContacteBinding.inflate(LayoutInflater.from(getContext()), parent, false);
            view = binding.getRoot();
            view.setTag(binding);
        } else {
            view = convertView;
            binding = (ItemContacteBinding) view.getTag();
        }

        Contacte c = contactes.get(position);
        binding.tvTitol.setText(c.getNomComplet());

        String subtitol = c.getTelefon();
        if (!c.getMail().isEmpty()) {
            subtitol = subtitol.isEmpty() ? c.getMail() : subtitol + " · " + c.getMail();
        }
        binding.tvSubtitol.setText(subtitol);

        binding.btnTrucar.setVisibility(c.getTelefon().isEmpty() ? View.GONE : View.VISIBLE);
        binding.btnMail.setVisibility(c.getMail().isEmpty() ? View.GONE : View.VISIBLE);

        binding.btnTrucar.setOnClickListener(v -> onTrucar.accept(c));
        binding.btnMail.setOnClickListener(v -> onMail.accept(c));
        binding.btnEsborrar.setOnClickListener(v -> onEsborrar.accept(c));

        return view;
    }
}
