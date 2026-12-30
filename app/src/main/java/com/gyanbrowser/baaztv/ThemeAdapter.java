package com.gyanbrowser.baaztv;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.util.SparseArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public final class ThemeAdapter extends RecyclerView.Adapter<ThemeAdapter.VH> {

    public interface Listener {
        void onThemeSelected(ThemeManager.ThemeSpec spec);
    }

    private final List<ThemeManager.ThemeSpec> themes = ThemeManager.getAllThemes();
    private final Listener listener;
    private final SparseArray<Bitmap> thumbCache = new SparseArray<>();
    private ThemeManager.ThemeSpec activeTheme;

    public ThemeAdapter(ThemeManager.ThemeSpec activeTheme, Listener listener) {
        this.activeTheme = activeTheme;
        this.listener = listener;
    }

    public void updateActiveTheme(ThemeManager.ThemeSpec activeTheme) {
        this.activeTheme = activeTheme;
        notifyDataSetChanged();
    }

    private Bitmap getDownsampledThumb(Resources res, int resId) {
        Bitmap cached = thumbCache.get(resId);
        if (cached != null) {
            return cached;
        }
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = 8; // 1920x1080 -> 240x135 (~130KB)
        Bitmap thumb = BitmapFactory.decodeResource(res, resId, opts);
        if (thumb != null) {
            thumbCache.put(resId, thumb);
        }
        return thumb;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_theme_card, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        ThemeManager.ThemeSpec spec = themes.get(position);
        boolean isSelected = spec.id.equals(activeTheme.id);
        holder.tvName.setText(isSelected ? spec.name + " ✓" : spec.name);
        holder.tvName.setTextColor(activeTheme.textColor);

        ThemeManager.clipToRoundedCorners(holder.previewFrame, 12f);
        Bitmap thumb = getDownsampledThumb(holder.itemView.getResources(), spec.backdropRes);
        if (thumb != null) {
            holder.ivPreview.setImageBitmap(thumb);
        } else {
            holder.ivPreview.setImageResource(spec.backdropRes);
        }
        holder.vMiniDock.setBackground(ThemeManager.createGlassShape(
                holder.itemView.getContext(), spec.dockBgColor, spec.borderColor, 8f, 1f));

        ThemeManager.attachFocusAnimation(holder.itemView, activeTheme, 16f, false);
        holder.itemView.setOnClickListener(v -> listener.onThemeSelected(spec));
    }

    @Override
    public int getItemCount() {
        return themes.size();
    }

    static final class VH extends RecyclerView.ViewHolder {
        final FrameLayout previewFrame;
        final ImageView ivPreview;
        final View vMiniDock;
        final TextView tvName;

        VH(@NonNull View itemView) {
            super(itemView);
            previewFrame = itemView.findViewById(R.id.themePreviewFrame);
            ivPreview = itemView.findViewById(R.id.ivThemePreview);
            vMiniDock = itemView.findViewById(R.id.vMiniDock);
            tvName = itemView.findViewById(R.id.tvThemeName);
        }
    }
}
