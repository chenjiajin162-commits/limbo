package com.max2idea.android.limbo.ui;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

/**
 * Material 3 card-based VM dashboard adapter supporting quick launch,
 * status badges, and secondary management actions.
 */
public class VmDashboardAdapter extends RecyclerView.Adapter<VmDashboardAdapter.VmViewHolder> {

    public static final class VmCardItem {
        public final String id;
        public final String name;
        public final String arch;
        public final int ramMb;
        public final int cpuCores;
        public final boolean running;

        public VmCardItem(String id, String name, String arch, int ramMb, int cpuCores, boolean running) {
            this.id = id;
            this.name = name;
            this.arch = arch;
            this.ramMb = ramMb;
            this.cpuCores = cpuCores;
            this.running = running;
        }
    }

    public interface OnVmActionListener {
        void onQuickLaunch(VmCardItem item);
        void onConfigure(VmCardItem item);
        void onSnapshots(VmCardItem item);
    }

    private final List<VmCardItem> items = new ArrayList<>();
    private final OnVmActionListener listener;

    public VmDashboardAdapter(OnVmActionListener listener) {
        this.listener = listener;
    }

    public void submitList(List<VmCardItem> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VmViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        Context ctx = parent.getContext();
        int pad = dp(ctx, 16);

        MaterialCardView card = new MaterialCardView(ctx);
        RecyclerView.LayoutParams cardLp = new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.setMargins(dp(ctx, 12), dp(ctx, 8), dp(ctx, 12), dp(ctx, 8));
        card.setLayoutParams(cardLp);
        card.setRadius(dp(ctx, 16));
        card.setCardElevation(dp(ctx, 2));
        card.setContentPadding(pad, pad, pad, pad);

        LinearLayout root = new LinearLayout(ctx);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout header = new LinearLayout(ctx);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView title = new TextView(ctx);
        title.setTextSize(18);
        title.setTypeface(null, Typeface.BOLD);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        header.addView(title, titleLp);

        TextView badge = new TextView(ctx);
        badge.setTextSize(11);
        badge.setTypeface(null, Typeface.BOLD);
        badge.setPadding(dp(ctx, 8), dp(ctx, 3), dp(ctx, 8), dp(ctx, 3));
        header.addView(badge);

        TextView specs = new TextView(ctx);
        specs.setTextSize(13);
        specs.setPadding(0, dp(ctx, 6), 0, dp(ctx, 12));

        LinearLayout actions = new LinearLayout(ctx);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END);

        MaterialButton btnSnapshots = new MaterialButton(ctx, null,
                com.google.android.material.R.attr.borderlessButtonStyle);
        btnSnapshots.setText("Snapshots");

        MaterialButton btnConfig = new MaterialButton(ctx, null,
                com.google.android.material.R.attr.materialButtonOutlinedStyle);
        btnConfig.setText("Configure");

        MaterialButton btnLaunch = new MaterialButton(ctx);
        btnLaunch.setText("Start");

        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.setMarginStart(dp(ctx, 8));

        actions.addView(btnSnapshots);
        actions.addView(btnConfig, btnLp);
        actions.addView(btnLaunch, btnLp);

        root.addView(header);
        root.addView(specs);
        root.addView(actions);
        card.addView(root);

        return new VmViewHolder(card, title, badge, specs, btnLaunch, btnConfig, btnSnapshots);
    }

    @Override
    public void onBindViewHolder(@NonNull VmViewHolder holder, int position) {
        VmCardItem item = items.get(position);
        holder.title.setText(item.name);
        holder.specs.setText(item.arch + "  •  " + item.ramMb + " MB RAM  •  " + item.cpuCores + " vCPU");

        GradientDrawable badgeBg = new GradientDrawable();
        badgeBg.setCornerRadius(dp(holder.itemView.getContext(), 10));
        if (item.running) {
            holder.badge.setText("RUNNING");
            holder.badge.setTextColor(Color.parseColor("#1B5E20"));
            badgeBg.setColor(Color.parseColor("#C8E6C9"));
            holder.btnLaunch.setText("Open");
        } else {
            holder.badge.setText("STOPPED");
            holder.badge.setTextColor(Color.parseColor("#424242"));
            badgeBg.setColor(Color.parseColor("#EEEEEE"));
            holder.btnLaunch.setText("Start");
        }
        holder.badge.setBackground(badgeBg);

        holder.btnLaunch.setOnClickListener(v -> {
            if (listener != null) listener.onQuickLaunch(item);
        });
        holder.btnConfig.setOnClickListener(v -> {
            if (listener != null) listener.onConfigure(item);
        });
        holder.btnSnapshots.setOnClickListener(v -> {
            if (listener != null) listener.onSnapshots(item);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class VmViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView badge;
        final TextView specs;
        final MaterialButton btnLaunch;
        final MaterialButton btnConfig;
        final MaterialButton btnSnapshots;

        VmViewHolder(@NonNull View itemView, TextView title, TextView badge, TextView specs,
                     MaterialButton btnLaunch, MaterialButton btnConfig, MaterialButton btnSnapshots) {
            super(itemView);
            this.title = title;
            this.badge = badge;
            this.specs = specs;
            this.btnLaunch = btnLaunch;
            this.btnConfig = btnConfig;
            this.btnSnapshots = btnSnapshots;
        }
    }

    private static int dp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
