package com.example.examenut2_cosmanrique;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class Ajustes extends AppCompatActivity {

    Toolbar toolbar;
    EditText etNombreUsuario;
    Switch swNotificaciones;
    Button btnGuardarAjustes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajustes);

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etNombreUsuario = findViewById(R.id.etNombreUsuario);
        swNotificaciones = findViewById(R.id.swNotificaciones);
        btnGuardarAjustes = findViewById(R.id.btnGuardarAjustes);

        SharedPreferences preferences = getSharedPreferences("MisAjustes", MODE_PRIVATE);
        String nombreGuardado = preferences.getString("nombre_usuario", "Lucía");
        boolean notifGuardado = preferences.getBoolean("notificaciones", true);

        etNombreUsuario.setText(nombreGuardado);
        swNotificaciones.setChecked(notifGuardado);

        btnGuardarAjustes.setOnClickListener(v -> {
            String nuevoNombre = etNombreUsuario.getText().toString().trim();
            if (nuevoNombre.isEmpty()) {
                nuevoNombre = "Lucía";
            }

            SharedPreferences.Editor editor = preferences.edit();
            editor.putString("nombre_usuario", nuevoNombre);
            editor.putBoolean("notificaciones", swNotificaciones.isChecked());
            editor.apply();

            Toast.makeText(this, "Ajustes guardados", Toast.LENGTH_SHORT).show();
            finish();
        });

        Button btnProbarRecordatorio = findViewById(R.id.btnProbarRecordatorio);
        btnProbarRecordatorio.setOnClickListener(v -> {
            androidx.work.OneTimeWorkRequest testRequest = new androidx.work.OneTimeWorkRequest.Builder(RecordatorioWorker.class).build();
            androidx.work.WorkManager.getInstance(this).enqueue(testRequest);
            Toast.makeText(this, "Recordatorio de prueba lanzado", Toast.LENGTH_SHORT).show();
        });
    }
}
