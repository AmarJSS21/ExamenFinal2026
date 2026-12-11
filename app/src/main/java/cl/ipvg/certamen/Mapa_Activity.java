package cl.ipvg.certamen;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class Mapa_Activity extends AppCompatActivity implements OnMapReadyCallback {

    private double latitud;
    private double longitud;
    private boolean esReferencial = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mapa);

        TextView tvInfoMapa = findViewById(R.id.tvInfoMapa);
        Button btnVolverPedido = findViewById(R.id.btnVolverPedido);

        latitud = getIntent().getDoubleExtra("latitud", 0.0);
        longitud = getIntent().getDoubleExtra("longitud", 0.0);

        if (latitud == 0.0 && longitud == 0.0) {
            latitud = -36.6066;
            longitud = -72.1034;
            esReferencial = true;
            tvInfoMapa.setText("Punto de Retiro Campo Fresco (Ubicación referencial)");
        } else {
            tvInfoMapa.setText("Retiro GPS: " + latitud + ", " + longitud);
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        btnVolverPedido.setOnClickListener(v -> finish());
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        LatLng puntoRetiro = new LatLng(latitud, longitud);
        String titulo = esReferencial
                ? "Retiro Pedido - Campo Fresco"
                : "Ubicación GPS del Cliente";

        googleMap.addMarker(new MarkerOptions()
                .position(puntoRetiro)
                .title(titulo));
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(puntoRetiro, 16f));
        googleMap.getUiSettings().setZoomControlsEnabled(true);
    }
}