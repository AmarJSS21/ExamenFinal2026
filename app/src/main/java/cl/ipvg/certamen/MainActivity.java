package cl.ipvg.certamen;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static class Producto {
        String nombre;
        String categoria;
        int precioKg;
        int imagenResId;

        Producto(String nombre, String categoria, int precioKg, int imagenResId) {
            this.nombre = nombre;
            this.categoria = categoria;
            this.precioKg = precioKg;
            this.imagenResId = imagenResId;
        }

        String etiqueta() {
            return nombre + " (" + categoria + ") - $" + precioKg + "/kg";
        }
    }

    private final List<Producto> catalogo = new ArrayList<>();
    private final List<Producto> filtrados = new ArrayList<>();
    private RecyclerView.Adapter<RecyclerView.ViewHolder> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        catalogo.add(new Producto("Tomate Limachino", "Ofertas", 1490, R.drawable.img_tomate));
        catalogo.add(new Producto("Palta Hass", "Frutas", 3890, R.drawable.img_palta));
        catalogo.add(new Producto("Lechuga Costina", "Verduras", 790, R.drawable.img_lechuga));
        catalogo.add(new Producto("Papa Cardenal", "Ofertas", 890, R.drawable.img_papa));
        catalogo.add(new Producto("Naranja Jugo", "Frutas", 1190, R.drawable.img_naranja));
        catalogo.add(new Producto("Zanahoria", "Verduras", 690, R.drawable.img_zanahoria));
        filtrados.addAll(catalogo);

        Spinner spCategoria = findViewById(R.id.spCategoria);
        RecyclerView rvProductos = findViewById(R.id.rvProductos);
        rvProductos.setLayoutManager(new LinearLayoutManager(this));

        String[] categorias = {"Todos", "Ofertas", "Verduras", "Frutas"};
        spCategoria.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, categorias));

        adapter = new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View v = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_producto, parent, false);
                return new RecyclerView.ViewHolder(v) { };
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
                Producto p = filtrados.get(position);
                TextView tv = holder.itemView.findViewById(R.id.tvItemProducto);
                ImageView iv = holder.itemView.findViewById(R.id.ivItemProducto);

                tv.setText(p.etiqueta());
                iv.setImageResource(p.imagenResId);

                holder.itemView.setOnClickListener(v -> {
                    Intent intent = new Intent(MainActivity.this, Pedido_Activity.class);
                    intent.putExtra("producto_texto", p.etiqueta());
                    intent.putExtra("precio_unitario", p.precioKg);
                    intent.putExtra("imagen_res_id", p.imagenResId);
                    startActivity(intent);
                });
            }

            @Override
            public int getItemCount() {
                return filtrados.size();
            }
        };
        rvProductos.setAdapter(adapter);

        spCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String sel = categorias[position];
                filtrados.clear();
                for (Producto p : catalogo) {
                    if ("Todos".equals(sel) || p.categoria.equals(sel)) {
                        filtrados.add(p);
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });
    }
}