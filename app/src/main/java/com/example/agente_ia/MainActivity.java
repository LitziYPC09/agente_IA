package com.example.agente_ia;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.agente_ia.db.DatabaseHelper;
import com.example.agente_ia.models.Producto;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private RecyclerView recyclerView;
    private ProductoAdapter adapter;
    private TabLayout tabLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Configurar modo oscuro
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        // Inicializar la base de datos
        dbHelper = new DatabaseHelper(this);

        // Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Configurar RecyclerView
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductoAdapter(dbHelper.getAllProductos());
        recyclerView.setAdapter(adapter);

        // Configurar TabLayout
        tabLayout = findViewById(R.id.tabLayout);
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filtrarProductos(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

        // Configurar FAB
        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(view -> mostrarDialogoAgregarProducto());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void filtrarProductos(int position) {
        List<Producto> productos;
        switch (position) {
            case 1: // Pendientes
                productos = dbHelper.getProductosPorEstado("Pendiente");
                break;
            case 2: // Comprados
                productos = dbHelper.getProductosPorEstado("Comprado");
                break;
            default: // Todos
                productos = dbHelper.getAllProductos();
                break;
        }
        adapter.actualizarProductos(productos);
    }

    private void mostrarDialogoAgregarProducto() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_producto, null);
        builder.setView(dialogView);

        EditText editTextNombre = dialogView.findViewById(R.id.editTextNombre);
        EditText editTextFecha = dialogView.findViewById(R.id.editTextFecha);
        RadioGroup radioGroupEstado = dialogView.findViewById(R.id.radioGroupEstado);

        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        editTextFecha.setText(dateFormat.format(calendar.getTime()));

        editTextFecha.setOnClickListener(v -> {
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    editTextFecha.setText(dateFormat.format(calendar.getTime()));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });

        builder.setTitle("Agregar Producto")
            .setPositiveButton("Guardar", (dialog, which) -> {
                String nombre = editTextNombre.getText().toString();
                String fecha = editTextFecha.getText().toString();
                String estado = radioGroupEstado.getCheckedRadioButtonId() == R.id.radioPendiente ?
                    "Pendiente" : "Comprado";

                Producto producto = new Producto(nombre, estado, fecha);
                dbHelper.insertarProducto(producto);
                filtrarProductos(tabLayout.getSelectedTabPosition());
            })
            .setNegativeButton("Cancelar", null);

        builder.create().show();
    }
}