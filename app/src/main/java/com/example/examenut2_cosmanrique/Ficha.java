package com.example.examenut2_cosmanrique;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class Ficha extends AppCompatActivity {

    // ELEMENTOS DE LA INTERFAZ
    TextView tvNombre;
    TextView tvDescripcion;
    TextView tvPrecio;
    TextView tvResumen;

    Button btnLlamar;
    Button btnWeb;
    Button btnComoLlegar;
    Button btnCompartir;
    Button btnEscribirResena;

    int position = -1;
    boolean resenado = false;
    boolean meGusta = false;

    private final ActivityResultLauncher<Intent> resenaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String resumen = result.getData().getStringExtra("resumen");
                    boolean nuevoMeGusta = result.getData().getBooleanExtra("meGusta", false);

                    if (resumen != null) {
                        tvResumen.setText(resumen);
                    }

                    resenado = true;
                    meGusta = nuevoMeGusta;

                    // NOTIFICAR A RUTA DE LOS CAMBIOS (PARA EL CHECK Y EL CORAZÓN)
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("position", position);
                    resultIntent.putExtra("resenado", resenado);
                    resultIntent.putExtra("meGusta", meGusta);
                    setResult(RESULT_OK, resultIntent);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // CARGAR EL XML
        setContentView(R.layout.activity_ficha);

        // RECUPERAR LOS ELEMENTOS
        tvNombre = findViewById(R.id.txtNombreProducto);
        tvDescripcion = findViewById(R.id.txtDescripcionProducto);
        tvPrecio = findViewById(R.id.txtPrecioProducto);
        tvResumen = findViewById(R.id.textView);

        btnLlamar = findViewById(R.id.btnLlamar);
        btnWeb = findViewById(R.id.btnWeb);
        btnComoLlegar = findViewById(R.id.btnComoLlegar);
        btnCompartir = findViewById(R.id.btnCompartir);
        btnEscribirResena = findViewById(R.id.btnEscribirResena);

        // RECUPERAR LOS DATOS DEL INTENT
        position = getIntent().getIntExtra("position", -1);
        String nombre = getIntent().getStringExtra("nombre");
        String tapa = getIntent().getStringExtra("tapa");
        String descripcion = getIntent().getStringExtra("descripcion");
        String precio = getIntent().getStringExtra("precio");
        resenado = getIntent().getBooleanExtra("resenado", false);
        meGusta = getIntent().getBooleanExtra("meGusta", false);

        // MOSTRAR LOS DATOS
        tvNombre.setText(nombre);
        tvDescripcion.setText(descripcion);
        tvPrecio.setText(precio);

        // 1. INTENT IMPLÍCITO: LLAMAR
        btnLlamar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_DIAL);
            intent.setData(Uri.parse("tel:912345678"));

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "No hay aplicación para realizar llamadas", Toast.LENGTH_SHORT).show();
            }
        });

        // 2. INTENT IMPLÍCITO: ABRIR WEB
        btnWeb.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"));

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "No hay navegador web instalado", Toast.LENGTH_SHORT).show();
            }
        });

        // 3. INTENT IMPLÍCITO: CÓMO LLEGAR (MAPAS)
        btnComoLlegar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=Madrid"));

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(intent);
            } else {
                Toast.makeText(this, "No hay aplicación de mapas instalada", Toast.LENGTH_SHORT).show();
            }
        });

        // 4. INTENT IMPLÍCITO: COMPARTIR
        btnCompartir.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, "¡Echa un vistazo al bar " + nombre + "!");

            Intent chooser = Intent.createChooser(intent, "Compartir con...");

            if (intent.resolveActivity(getPackageManager()) != null) {
                startActivity(chooser);
            } else {
                Toast.makeText(this, "No hay aplicación para compartir", Toast.LENGTH_SHORT).show();
            }
        });

        // 5. INTENT EXPLÍCITO: ESCRIBIR RESEÑA (ABRIR NUEVA.CLASS ESPERANDO RESULTADO)
        btnEscribirResena.setOnClickListener(v -> {
            Intent intent = new Intent(Ficha.this, Nueva.class);
            intent.putExtra("tapa", tapa);
            intent.putExtra("precio", precio);
            resenaLauncher.launch(intent);
        });

    }
}
