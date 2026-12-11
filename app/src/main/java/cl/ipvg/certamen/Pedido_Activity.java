package cl.ipvg.certamen;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.firebase.FirebaseApp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class Pedido_Activity extends AppCompatActivity implements SensorEventListener {

    private static final int REQ_LOCATION = 100;

    private TextView tvProductoSel, tvTotal, tvGps, tvSensor, tvResumenBd;
    private EditText etCantidad, etCliente;

    private String productoTexto;
    private int precioUnitario;
    private double latitud = 0.0;
    private double longitud = 0.0;

    private SensorManager sensorManager;
    private Sensor acelerometro;
    private LocationManager locationManager;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            setContentView(R.layout.activity_pedido);

            try {
                FirebaseApp.initializeApp(this);
                db = FirebaseFirestore.getInstance();
            } catch (Exception e) {
                Toast.makeText(this, "Aviso Firebase: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }

            sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
            if (sensorManager != null) {
                acelerometro = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            }
            locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);

            tvProductoSel = findViewById(R.id.tvProductoSel);
            tvTotal = findViewById(R.id.tvTotal);
            tvGps = findViewById(R.id.tvGps);
            tvSensor = findViewById(R.id.tvSensor);
            tvResumenBd = findViewById(R.id.tvResumenBd);
            etCantidad = findViewById(R.id.etCantidad);
            etCliente = findViewById(R.id.etCliente);

            Button btnCalcular = findViewById(R.id.btnCalcular);
            Button btnGps = findViewById(R.id.btnGps);
            Button btnVerMapa = findViewById(R.id.btnVerMapa);
            Button btnConfirmar = findViewById(R.id.btnConfirmar);

            productoTexto = getIntent().getStringExtra("producto_texto");
            precioUnitario = getIntent().getIntExtra("precio_unitario", 1000);
            if (productoTexto == null) {
                productoTexto = "Producto Campo Fresco";
            }
            if (tvProductoSel != null) tvProductoSel.setText(productoTexto);

            if (btnCalcular != null) btnCalcular.setOnClickListener(v -> calcularTotal());
            if (btnGps != null) btnGps.setOnClickListener(v -> solicitarUbicacion());
            if (btnVerMapa != null) {
                btnVerMapa.setOnClickListener(v -> {
                    Intent intent = new Intent(Pedido_Activity.this, Mapa_Activity.class);
                    intent.putExtra("latitud", latitud);
                    intent.putExtra("longitud", longitud);
                    startActivity(intent);
                });
            }
            if (btnConfirmar != null) btnConfirmar.setOnClickListener(v -> guardarPedido());

            if (db != null) {
                actualizarContadorFirestore();
            }
        } catch (Exception e) {
            Toast.makeText(this, "ERROR EN PEDIDO: " + e.toString(), Toast.LENGTH_LONG).show();
        }
    }

    private int calcularTotal() {
        String cantStr = etCantidad.getText().toString().trim();
        if (cantStr.isEmpty()) {
            etCantidad.setError("Ingresa cantidad");
            return -1;
        }
        int cantidad = Integer.parseInt(cantStr);
        if (cantidad <= 0) {
            etCantidad.setError("Debe ser mayor a 0");
            return -1;
        }
        int total = cantidad * precioUnitario;
        tvTotal.setText("Total: $" + total);
        return total;
    }

    private void solicitarUbicacion() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, REQ_LOCATION);
            return;
        }
        obtenerCoordenadas();
    }

    private void obtenerCoordenadas() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }
        try {
            Location last = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
            if (last == null) {
                last = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            }
            if (last != null) {
                latitud = last.getLatitude();
                longitud = last.getLongitude();
                tvGps.setText("Retiro GPS: " + latitud + ", " + longitud);
            } else {
                tvGps.setText("Buscando señal GPS...");
            }

            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 2000, 1, new LocationListener() {
                @Override
                public void onLocationChanged(@NonNull Location location) {
                    latitud = location.getLatitude();
                    longitud = location.getLongitude();
                    tvGps.setText("Retiro GPS: " + latitud + ", " + longitud);
                    locationManager.removeUpdates(this);
                }
            });
        } catch (Exception e) {
            tvGps.setText("GPS no disponible en emulador");
        }
    }

    private void guardarPedido() {
        if (db == null) {
            Toast.makeText(this, "Firebase no inicializado", Toast.LENGTH_SHORT).show();
            return;
        }
        String cliente = etCliente.getText().toString().trim();
        if (cliente.isEmpty() || cliente.length() < 2) {
            etCliente.setError("Ingresa nombre válido");
            return;
        }
        int total = calcularTotal();
        if (total < 0) {
            return;
        }

        int cantidad = Integer.parseInt(etCantidad.getText().toString().trim());

        Map<String, Object> pedido = new HashMap<>();
        pedido.put("cliente", cliente);
        pedido.put("producto", productoTexto);
        pedido.put("cantidad", cantidad);
        pedido.put("total", total);
        pedido.put("latitud", latitud);
        pedido.put("longitud", longitud);

        db.collection("pedidos")
                .add(pedido)
                .addOnSuccessListener(docRef -> {
                    Toast.makeText(this, "Pedido guardado en Firebase", Toast.LENGTH_SHORT).show();
                    actualizarContadorFirestore();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error Firestore: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void actualizarContadorFirestore() {
        db.collection("pedidos")
                .get()
                .addOnSuccessListener(snap ->
                        tvResumenBd.setText("Pedidos en Firebase: " + snap.size()));
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_LOCATION && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            obtenerCoordenadas();
        } else {
            Toast.makeText(this, "Permiso GPS denegado", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (tvSensor != null) {
            tvSensor.setText(String.format("Acelerómetro X:%.1f Y:%.1f Z:%.1f",
                    event.values[0], event.values[1], event.values[2]));
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { }

    @Override
    protected void onResume() {
        super.onResume();
        if (sensorManager != null && acelerometro != null) {
            sensorManager.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
    }
}