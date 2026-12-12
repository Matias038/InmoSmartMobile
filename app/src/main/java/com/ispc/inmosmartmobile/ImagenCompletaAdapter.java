
package com.ispc.inmosmartmobile;

import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class ImagenCompletaAdapter extends
        RecyclerView.Adapter<ImagenCompletaAdapter.VH> {

    private final List<String> imagenes;

    public ImagenCompletaAdapter(List<String> imagenes) {
        this.imagenes = imagenes;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        ImageView imagen = new ImageView(parent.getContext());

        imagen.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));

        imagen.setScaleType(ImageView.ScaleType.FIT_CENTER);

        return new VH(imagen);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {

        Glide.with(holder.imagen.getContext())
                .load(imagenes.get(position))
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.imagen);
    }

    @Override
    public int getItemCount() {
        return imagenes.size();
    }

    static class VH extends RecyclerView.ViewHolder {

        ImageView imagen;

        VH(ImageView imagen) {
            super(imagen);
            this.imagen = imagen;
        }
    }
}
