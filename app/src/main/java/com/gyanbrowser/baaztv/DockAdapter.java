package com.gyanbrowser.baaztv;

import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public final class DockAdapter extends RecyclerView.Adapter<DockAdapter.VH> {

    public interface Listener {
        void onAppClick(AppInfo app);
        void onAppLongPress(AppInfo app);
        void onPressDownFromDock();
    }

    private final List<AppInfo> items = new ArrayList<>();
    private final AppRepository repo;
    private final Listener listener;
    private ThemeManager.ThemeSpec theme;

    public DockAdapter(AppRepository repo, ThemeManager.ThemeSpec theme, Listener listener) {
        this.repo = repo;
        this.theme = theme;
        this.listener = listener;
    }

    public void setItems(List<AppInfo> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    public void updateTheme(ThemeManager.ThemeSpec theme) {
        this.theme = theme;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_dock_app, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        AppInfo app = items.get(position);
        holder.tvLabel.setText(app.label);
        holder.tvLabel.setTextColor(theme.textColor);
        ThemeManager.clipToRoundedCorners(holder.tileContainer, 16f);
        repo.loadTileInto(app.packageName, holder.ivBannerBg, holder.ivIcon);
        ThemeManager.attachTileFocusAnimation(holder.itemView, holder.vFocusRing, holder.tvLabel, theme);

        holder.itemView.setOnClickListener(v -> listener.onAppClick(app));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onAppLongPress(app);
            return true;
        });
        holder.itemView.setOnKeyListener((v, keyCode, event) -> {
            if (event.getAction() == KeyEvent.ACTION_DOWN && keyCode == KeyEvent.KEYCODE_DPAD_DOWN) {
                listener.onPressDownFromDock();
                return true;
            }
            return false;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class VH extends RecyclerView.ViewHolder {
        final FrameLayout tileContainer;
        final ImageView ivBannerBg;
        final ImageView ivIcon;
        final View vFocusRing;
        final TextView tvLabel;

        VH(@NonNull View itemView) {
            super(itemView);
            tileContainer = itemView.findViewById(R.id.tileContainer);
            ivBannerBg = itemView.findViewById(R.id.ivBannerBg);
            ivIcon = itemView.findViewById(R.id.ivAppIcon);
            vFocusRing = itemView.findViewById(R.id.vFocusRing);
            tvLabel = itemView.findViewById(R.id.tvAppLabel);
        }
    }
}
