package com.ispc.inmosmartmobile;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import java.util.ArrayList;


public class ImagenCompletaActivity extends AppCompatActivity {
    private android.widget.TextView tvContadorImagenes;
    private int totalImagenes;
    private ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_imagen_completa);

        viewPager = findViewById(R.id.viewPagerImagenes);
        tvContadorImagenes = findViewById(R.id.tvContadorImagenes);

        ArrayList<String> imagenes =
                getIntent().getStringArrayListExtra("imagenes");

        int posicion = getIntent().getIntExtra("posicion", 0);

        if (imagenes == null || imagenes.isEmpty()) {
            Toast.makeText(this, "No hay imágenes disponibles",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (posicion < 0 || posicion >= imagenes.size()) {
            posicion = 0;
        }

        ImagenCompletaAdapter adapter =
                new ImagenCompletaAdapter(imagenes);

        viewPager.setAdapter(adapter);
        viewPager.setCurrentItem(posicion, false);

        totalImagenes = imagenes.size();

        actualizarContador(posicion);

        viewPager.registerOnPageChangeCallback(
                new ViewPager2.OnPageChangeCallback() {
                    @Override
                    public void onPageSelected(int position) {
                        actualizarContador(position);
                    }
                }
        );
    }
    private void actualizarContador(int posicion) {
        tvContadorImagenes.setText(
                (posicion + 1) + " / " + totalImagenes
        );
    }
}
