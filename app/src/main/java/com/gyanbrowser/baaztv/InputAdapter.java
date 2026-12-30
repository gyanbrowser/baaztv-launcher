package com.gyanbrowser.baaztv;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public final class InputAdapter extends RecyclerView.Adapter<InputAdapter.VH> {

    public interface Listener {
        void onSwitch(InputManagerHelper.InputItem item);
        void onRename(InputManagerHelper.InputItem item);
        void onHide(InputManagerHelper.InputItem item);
    }

    private final List<InputManagerHelper.InputItem> items = new ArrayList<>();
    private final Listener listener;
    private ThemeManager.ThemeSpec theme;

    public InputAdapter(ThemeManager.ThemeSpec theme, Listener listener) {
        this.theme = theme;
        this.listener = listener;
    }

    public void setItems(List<InputManagerHelper.InputItem> newItems) {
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
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_input_row, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        InputManagerHelper.InputItem item = items.get(position);
        holder.tvName.setText(item.displayName + "  •  " + item.statusText);
        holder.tvName.setTextColor(theme.textColor);
        holder.itemView.setBackground(ThemeManager.createGlassShape(
                holder.itemView.getContext(), theme.cardBgColor, theme.borderColor, 14f, 1f));

        holder.btnSwitch.setTextColor(theme.textColor);
        holder.btnRename.setTextColor(theme.textColor);
        holder.btnHide.setTextColor(theme.textColor);

        ThemeManager.attachFocusAnimation(holder.btnSwitch, theme, 10f, false);
        ThemeManager.attachFocusAnimation(holder.btnRename, theme, 10f, false);
        ThemeManager.attachFocusAnimation(holder.btnHide, theme, 10f, false);

        holder.btnSwitch.setOnClickListener(v -> listener.onSwitch(item));
        holder.btnRename.setOnClickListener(v -> listener.onRename(item));
        holder.btnHide.setOnClickListener(v -> listener.onHide(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class VH extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView btnSwitch;
        final TextView btnRename;
        final TextView btnHide;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvInputName);
            btnSwitch = itemView.findViewById(R.id.btnSwitchInput);
            btnRename = itemView.findViewById(R.id.btnRenameInput);
            btnHide = itemView.findViewById(R.id.btnHideInput);
        }
    }
}
