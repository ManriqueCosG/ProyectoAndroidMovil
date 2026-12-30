package com.example.examenut2_cosmanrique;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.examenut2_cosmanrique.database.GastroVoteRepositorio;
import com.example.examenut2_cosmanrique.database.clases.Resena;

public class Nueva extends AppCompatActivity {

    Toolbar toolbar;
    RadioGroup rgTamano;
    RatingBar ratingBar;
    TextView tvValoracion;
    SeekBar seekCalidad;
    TextView tvCalidad;
    CheckBox cbVegetariana, cbSinGluten, cbPicante, cbEstudiante;
    Switch swMeGusta;
    EditText etOpinion;
    Button btnLimpiar, btnPublicar;

    int resenaId = -1;
    int barId = -1;
    String tapa = "";
    String precioStr = "0";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_nueva);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        getSupportActionBar().setDisplayShowTitleEnabled(false);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        toolbar.setNavigationOnClickListener(v -> {
            if (esFormularioRellenado()) {
                mostrarDialogoDescartar();
            } else {
                finish();
            }
        });

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (esFormularioRellenado()) {
                    mostrarDialogoDescartar();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        rgTamano = findViewById(R.id.rgTamano);
        ratingBar = findViewById(R.id.ratingBar);
        tvValoracion = findViewById(R.id.tvValoracion);
        seekCalidad = findViewById(R.id.seekCalidad);
        tvCalidad = findViewById(R.id.tvCalidad);

        cbVegetariana = findViewById(R.id.cbVegetariana);
        cbSinGluten = findViewById(R.id.cbSinGluten);
        cbPicante = findViewById(R.id.cbPicante);
        cbEstudiante = findViewById(R.id.cbEstudiante);

        swMeGusta = findViewById(R.id.swMeGusta);
        etOpinion = findViewById(R.id.etOpinion);

        btnLimpiar = findViewById(R.id.btnLimpiar);
        btnPublicar = findViewById(R.id.btnPublicar);

        if (getIntent() != null) {
            resenaId = getIntent().getIntExtra("resenaId", -1);
            barId = getIntent().getIntExtra("barId", -1);
            tapa = getIntent().getStringExtra("tapa");
            precioStr = getIntent().getStringExtra("precio");

            if (resenaId != -1) {
                int puntuacionIntent = getIntent().getIntExtra("puntuacion", 4);
                int calidadIntent = getIntent().getIntExtra("calidad", 7);
                String tamanoIntent = getIntent().getStringExtra("tamano");
                String comentarioIntent = getIntent().getStringExtra("comentario");
                boolean estudianteIntent = getIntent().getBooleanExtra("estudiante", false);
                boolean meGustaIntent = getIntent().getBooleanExtra("meGusta", false);
                String etiquetasIntent = getIntent().getStringExtra("etiquetas");

                ratingBar.setRating(puntuacionIntent);
                seekCalidad.setProgress(calidadIntent);
                if (comentarioIntent != null) etOpinion.setText(comentarioIntent);
                cbEstudiante.setChecked(estudianteIntent);
                swMeGusta.setChecked(meGustaIntent);

                if (etiquetasIntent != null) {
                    cbVegetariana.setChecked(etiquetasIntent.contains("Vegetariana"));
                    cbSinGluten.setChecked(etiquetasIntent.contains("Sin gluten"));
                    cbPicante.setChecked(etiquetasIntent.contains("Picante"));
                }

                if (tamanoIntent != null) {
                    if (tamanoIntent.contains("Tapa")) rgTamano.check(R.id.rbTapa);
                    else if (tamanoIntent.contains("Ración")) rgTamano.check(R.id.rbRacion);
                    else rgTamano.check(R.id.rbMedia);
                }
            }
        }

        if (tapa == null) tapa = "";
        if (precioStr == null) precioStr = "0";

        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) -> {
            if (rating == 0) {
                tvValoracion.setText(R.string.sin_puntuar);
            } else if (rating <= 1) {
                tvValoracion.setText(R.string.puntuacion_mejorable);
            } else if (rating <= 2) {
                tvValoracion.setText(R.string.puntuacion_correcta);
            } else if (rating <= 4) {
                tvValoracion.setText(R.string.puntuacion_muy_buena);
            } else {
                tvValoracion.setText(R.string.puntuacion_espectacular);
            }
        });

        seekCalidad.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvCalidad.setText(getString(R.string.calidad_valor, progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnLimpiar.setOnClickListener(v -> {
            rgTamano.check(R.id.rbMedia);

            ratingBar.setRating(4);
            tvValoracion.setText(R.string.puntuacion_muy_buena);

            seekCalidad.setProgress(7);
            tvCalidad.setText(getString(R.string.calidad_valor, 7));

            cbVegetariana.setChecked(false);
            cbSinGluten.setChecked(false);
            cbPicante.setChecked(false);

            swMeGusta.setChecked(false);
            cbEstudiante.setChecked(true);

            etOpinion.setText("");

            Toast.makeText(Nueva.this, R.string.toast_formulario_limpio, Toast.LENGTH_SHORT).show();
        });

        btnPublicar.setOnClickListener(v -> {
            if (ratingBar.getRating() == 0) {
                Toast.makeText(Nueva.this, R.string.toast_puntuar, Toast.LENGTH_SHORT).show();
                return;
            }

            String nombreTapa = tapa;

            int seleccionado = rgTamano.getCheckedRadioButtonId();
            String tamano = "";

            if (seleccionado == R.id.rbTapa) {
                tamano = getString(R.string.tamano_tapa);
            } else if (seleccionado == R.id.rbMedia) {
                tamano = getString(R.string.tamano_media_completo);
            } else if (seleccionado == R.id.rbRacion) {
                tamano = getString(R.string.tamano_racion);
            }

            float puntuacion = ratingBar.getRating();
            int calidad = seekCalidad.getProgress();

            double precioBase = 0;
            try {
                precioBase = Double.parseDouble(
                        precioStr.replace("€", "").replace(",", ".").trim()
                );
            } catch (Exception ignored) {}

            double precio = precioBase;
            if (seleccionado == R.id.rbTapa) {
                precio = precioBase;
            } else if (seleccionado == R.id.rbMedia) {
                precio = precioBase * 2;
            } else if (seleccionado == R.id.rbRacion) {
                precio = precioBase * 3;
            }

            boolean descuentoEstudiante = cbEstudiante.isChecked();
            double descuento = 0;
            if (descuentoEstudiante) {
                descuento = precio * 0.10;
            }

            double precioFinal = precio - descuento;

            String etiquetas = "";
            if (cbVegetariana.isChecked()) {
                etiquetas += getString(R.string.etiqueta_vegetariana) + ", ";
            }
            if (cbSinGluten.isChecked()) {
                etiquetas += getString(R.string.etiqueta_sin_gluten) + ", ";
            }
            if (cbPicante.isChecked()) {
                etiquetas += getString(R.string.etiqueta_picante) + ", ";
            }

            if (etiquetas.isEmpty()) {
                etiquetas = getString(R.string.valor_ninguna);
            } else {
                etiquetas = etiquetas.substring(0, etiquetas.length() - 2);
            }

            String meGusta = swMeGusta.isChecked()
                    ? getString(R.string.valor_si)
                    : getString(R.string.valor_no);

            String comentario = etOpinion.getText().toString().trim();
            if (comentario.isEmpty()) {
                comentario = getString(R.string.valor_sin_comentario);
            }

            String precioBaseTexto = String.format(java.util.Locale.getDefault(), "%.2f €", precioBase);
            String precioTexto = String.format(java.util.Locale.getDefault(), "%.2f €", precio);
            String descuentoTexto = String.format(java.util.Locale.getDefault(), "%.2f €", descuento);
            String precioFinalTexto = String.format(java.util.Locale.getDefault(), "%.2f €", precioFinal);

            String textoDescuento;
            if (descuentoEstudiante) {
                textoDescuento = getString(R.string.valor_descuento, descuentoTexto);
            } else {
                textoDescuento = getString(R.string.valor_sin_descuento);
            }

            String resumen = getString(R.string.titulo_resumen) + "\n\n"
                    + getString(R.string.resumen_tapa, nombreTapa) + "\n"
                    + getString(R.string.resumen_tamano, tamano) + "\n"
                    + getString(R.string.resumen_puntuacion, String.valueOf(puntuacion)) + "\n"
                    + getString(R.string.resumen_calidad, calidad) + "\n"
                    + getString(R.string.resumen_precio_base, precioBaseTexto) + "\n"
                    + getString(R.string.resumen_precio_tamano, precioTexto) + "\n"
                    + getString(R.string.resumen_descuento, textoDescuento) + "\n"
                    + getString(R.string.resumen_precio_final, precioFinalTexto) + "\n"
                    + getString(R.string.resumen_me_gusta, meGusta) + "\n"
                    + getString(R.string.resumen_etiquetas, etiquetas) + "\n"
                    + getString(R.string.resumen_comentario, comentario);

            Runnable alTerminar = () -> {
                Intent data = new Intent();
                data.putExtra("resumen", resumen);
                data.putExtra("meGusta", swMeGusta.isChecked());
                setResult(RESULT_OK, data);

                Toast.makeText(Nueva.this, R.string.toast_publicada, Toast.LENGTH_SHORT).show();
                finish();
            };

            if (resenaId != -1) {
                GastroVoteRepositorio repositorio = new GastroVoteRepositorio(Nueva.this);
                Resena resena = new Resena(
                        barId,
                        (int) puntuacion,
                        calidad,
                        tamano,
                        precioFinal,
                        etiquetas,
                        swMeGusta.isChecked(),
                        descuentoEstudiante,
                        comentario,
                        System.currentTimeMillis()
                );
                resena.resenaId = resenaId;
                repositorio.actualizarResena(resena, alTerminar);
            } else if (barId != -1) {
                GastroVoteRepositorio repositorio = new GastroVoteRepositorio(Nueva.this);
                Resena resena = new Resena(
                        barId,
                        (int) puntuacion,
                        calidad,
                        tamano,
                        precioFinal,
                        etiquetas,
                        swMeGusta.isChecked(),
                        descuentoEstudiante,
                        comentario,
                        System.currentTimeMillis()
                );
                repositorio.guardarResenaParaBar(barId, resena, alTerminar);
            } else {
                alTerminar.run();
            }
        });
    }

    private boolean esFormularioRellenado() {
        return ratingBar.getRating() > 0
                || !etOpinion.getText().toString().trim().isEmpty()
                || cbVegetariana.isChecked()
                || cbSinGluten.isChecked()
                || cbPicante.isChecked()
                || swMeGusta.isChecked();
    }

    private void mostrarDialogoDescartar() {
        new AlertDialog.Builder(this)
                .setTitle("¿Descartar la reseña?")
                .setMessage("Tienes cambios sin publicar. ¿Estás seguro de que deseas salir?")
                .setPositiveButton("Sí, descartar", (dialog, which) -> finish())
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
