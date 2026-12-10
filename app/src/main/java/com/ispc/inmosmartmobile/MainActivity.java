package com.ispc.inmosmartmobile;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.cardview.widget.CardView;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextView tvBannerSaludo;
    private TextView tvUsuarioBienvenido;
    private TextView tvInicialUsuario;
    private BottomNavigationView bottomNavigation;
    private ViewPager2 viewPagerCarrusel;
    private TabLayout tabIndicator;
    private Handler carruselHandler;
    private Runnable carruselRunnable;

    private CardView cardSearch;
    private ViewPager2 viewPagerPropiedades;
    private TabLayout tabPropiedadesIndicator;
    private InmueblesAdapter inmueblesAdapter;

    private Handler propiedadesHandler;
    private Runnable propiedadesRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        setContentView(R.layout.activity_main);

        // Enlaza componentes con los ID del XML
        tvBannerSaludo = findViewById(R.id.tvBannerSaludo);
        tvUsuarioBienvenido = findViewById(R.id.tvUsuarioBienvenido);
        tvInicialUsuario = findViewById(R.id.tvInicialUsuario);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        viewPagerCarrusel = findViewById(R.id.viewPagerCarrusel);
        tabIndicator = findViewById(R.id.tabIndicator);
        cardSearch = findViewById(R.id.cardSearch);
        viewPagerPropiedades = findViewById(R.id.viewPagerPropiedades);
        tabPropiedadesIndicator = findViewById(R.id.tabPropiedadesIndicator);

        // Configuración del RecyclerView con tu adapter existente
        inmueblesAdapter = new InmueblesAdapter(new ArrayList<>(),
                R.layout.item_inmueble_carrusel);
        viewPagerPropiedades.setAdapter(inmueblesAdapter);

        new TabLayoutMediator(tabPropiedadesIndicator,
                viewPagerPropiedades,
                (tab, position) -> {}
                ).attach();
        cargarPropiedadesDesdeApi();

        // Configuración del carrusel con imágenes
        List<Integer> imagenesCarrusel = new ArrayList<>();
        imagenesCarrusel.add(R.drawable.casa5);
        imagenesCarrusel.add(R.drawable.casa1);
        imagenesCarrusel.add(R.drawable.casa2);
        imagenesCarrusel.add(R.drawable.casa4);

        viewPagerCarrusel.setAdapter(new SliderAdapter(imagenesCarrusel));

        new TabLayoutMediator(tabIndicator, viewPagerCarrusel, (tab, position) -> {
        }).attach();

        iniciarAutoScroll(imagenesCarrusel.size());

        // Datos del usuario desde LoginActivity
        String usuario = getIntent().getStringExtra("Extra_USUARIO");
        if (usuario != null && !usuario.trim().isEmpty()) {
            tvUsuarioBienvenido.setText("¡Hola, " + usuario + "!");
            tvInicialUsuario.setText(usuario.trim().substring(0, 1).toUpperCase());
        } else {
            tvUsuarioBienvenido.setText("¡Bienvenido/a!");
            tvInicialUsuario.setText("?");
        }

        tvInicialUsuario.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ProfileActivity.class)));

        if (cardSearch != null) {
            cardSearch.setOnClickListener(v ->
                    startActivity(new Intent(MainActivity.this, ActivityPropiedades.class)));
        }

        View btnEscribinos = findViewById(R.id.btnEscribinos);
        if (btnEscribinos != null) {
            btnEscribinos.setOnClickListener(v ->
                    startActivity(new Intent(MainActivity.this, contact.class)));
        }

        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.nav_contacto) {
                startActivity(new Intent(MainActivity.this, contact.class));
                return true;
            } else if (itemId == R.id.nav_buscar) {
                startActivity(new Intent(MainActivity.this, ActivityPropiedades.class));
                return true;
            } else if (itemId == R.id.nav_menu) {
                return true;
            } else if (itemId == R.id.nav_mas) {
                View viewMas = bottomNavigation.findViewById(R.id.nav_mas);
                mostrarMenuDesplegable(viewMas != null ? viewMas : bottomNavigation);
                return true;
            }
            return false;
        });
    }

    private void cargarPropiedadesDesdeApi() {

        InmueblesApi api = RetrofitClient.getApi();

        api.getInmueblesFiltrados(null, null, null)
                .enqueue(new Callback<List<Inmueble>>() {

                    @Override
                    public void onResponse(
                            Call<List<Inmueble>> call,
                            Response<List<Inmueble>> response) {

                        if (response.isSuccessful() && response.body() != null) {

                            List<Inmueble> propiedades = response.body();


                            if (propiedades.size() > 5) {
                                propiedades = propiedades.subList(0, 5);
                            }

                            inmueblesAdapter.actualizarLista(propiedades);

                            if (propiedades.size() > 1) {
                                iniciarAutoScrollPropiedades();
                            }

                        } else {
                            Toast.makeText(MainActivity.this,
                                    "No se pudieron cargar las propiedades",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<List<Inmueble>> call,
                            Throwable t) {

                        Toast.makeText(MainActivity.this,
                                "Error de conexión con el servidor",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void iniciarAutoScrollPropiedades() {

        if (propiedadesHandler != null && propiedadesRunnable != null) {
            propiedadesHandler.removeCallbacks(propiedadesRunnable);
        }

        propiedadesHandler = new Handler();

        propiedadesRunnable = new Runnable() {
            @Override
            public void run() {

                int cantidad = inmueblesAdapter.getItemCount();

                if (cantidad > 1) {

                    int siguiente =
                            (viewPagerPropiedades.getCurrentItem() + 1) % cantidad;

                    viewPagerPropiedades.setCurrentItem(siguiente, true);

                    propiedadesHandler.postDelayed(this, 5000);
                }
            }
        };

        propiedadesHandler.postDelayed(propiedadesRunnable, 5000);
    }
    private void iniciarAutoScroll(int cantidadImagenes) {
        carruselHandler = new Handler();
        carruselRunnable = new Runnable() {
            @Override
            public void run() {
                int siguiente = (viewPagerCarrusel.getCurrentItem() + 1) % cantidadImagenes;
                viewPagerCarrusel.setCurrentItem(siguiente, true);
                carruselHandler.postDelayed(this, 3000);
            }
        };
        carruselHandler.postDelayed(carruselRunnable, 3000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (propiedadesHandler != null && propiedadesRunnable != null) {
            propiedadesHandler.removeCallbacks(propiedadesRunnable);
        }

        if (carruselHandler != null && carruselRunnable != null) {
            carruselHandler.removeCallbacks(carruselRunnable);
        }
    }

    private void mostrarMenuDesplegable(View anchorView) {
        PopupMenu popup = new PopupMenu(MainActivity.this, anchorView);
        popup.getMenuInflater().inflate(R.menu.menu_mas, popup.getMenu());

        popup.setOnMenuItemClickListener(menuItem -> {
            int itemId = menuItem.getItemId();
            if (itemId == R.id.sub_nosotros) {
                startActivity(new Intent(MainActivity.this, QuienesSomosActivity.class));
                return true;
            }
            if (itemId == R.id.sub_perfil) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                return true;
            }
            if (itemId == R.id.sub_favoritos) {
                startActivity(new Intent(MainActivity.this, FavoritosActivity.class));
                return true;
            }
            return false;
        });

        popup.show();
    }
}
