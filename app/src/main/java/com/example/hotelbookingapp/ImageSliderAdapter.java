package com.example.hotelbookingapp;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ImageSliderAdapter extends RecyclerView.Adapter<ImageSliderAdapter.SliderViewHolder> {
    private Context context;
    private List<Integer> images;

    public ImageSliderAdapter(Context context) {
        this.context = context;
        this.images = new ArrayList<>();
        loadRandomImages();
    }

    private void loadRandomImages() {
        // Reflection: Find all drawables starting with "img"
        Field[] drawablesFields = R.drawable.class.getFields();
        for (Field field : drawablesFields) {
            try {
                String name = field.getName();
                if (name.startsWith("img")) {
                    images.add(field.getInt(null));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        // Shuffle images for the random effect
        Collections.shuffle(images);

        // Fallback if no "img_" files are found
        if (images.isEmpty()) {
            images.add(R.drawable.hotel1);
        }
    }

    @NonNull
    @Override
    public SliderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_image_slider, parent, false);
        return new SliderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SliderViewHolder holder, int position) {
        holder.imageView.setImageResource(images.get(position));
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class SliderViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        public SliderViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.sliderImage);
        }
    }
}