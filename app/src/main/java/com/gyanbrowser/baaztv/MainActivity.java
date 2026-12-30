package com.gyanbrowser.baaztv;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class MainActivity extends Activity {

    private static final int MAX_DOCK_APPS = 6;

    private PrefsManager prefs;
    private AppRepository appRepo;
    private ThemeManager.ThemeSpec currentTheme;

    private ImageView ivBackground;
    private View vScrim;
    private LinearLayout brandBadge;
    private TextView tvBrandName;
    private LinearLayout navPillBar;
    private TextView tabHome, tabInputs, tabThemes, tabTools, tabSettings;
    private TextClock textClock;
    private LinearLayout bottomSection;
    private TextView tvInputStatus, btnAllAppsChevron;
    private LinearLayout dockContainer;

    private LinearLayout toolsOverlay, themesOverlay, inputsOverlay, settingsOverlay, drawerOverlay;
    private TextView tvToolsTitle, tvThemesTitle, tvInputsTitle, tvNoInputs, tvSettingsTitle, tvDrawerTitle, tvDrawerHint;
    private LinearLayout toolCalibrator, toolBoot, toolParental;
    private ImageView ivToolCalibrator, ivToolBoot, ivToolParental;
    private TextView tvToolCalibrator, tvToolBoot, tvToolParental;
    private TextView btnSettingToggleBadge, btnSettingDefaultLauncher, btnSettingResetDock, btnSettingSystemSettings, btnSettingClose;

    private RecyclerView dockRecyclerView, drawerRecyclerView, themesRecyclerView, inputsRecyclerView;
    private DockAdapter dockAdapter;
    private DrawerAdapter drawerAdapter;
    private ThemeAdapter themeAdapter;
    private InputAdapter inputAdapter;

    private final List<AppInfo> allInstalledApps = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = new PrefsManager(this);
        appRepo = new AppRepository(this);
        currentTheme = ThemeManager.getThemeById(prefs.getThemeId());

        bindViews();
        setupRecyclerViews();
        setupClickListeners();
        applyTheme(currentTheme);
        updateBrandBadgeVisibility();
        updateInputStatusLabel();
        loadApps();

        dockRecyclerView.requestFocus();
    }

    private void bindViews() {
        ivBackground = findViewById(R.id.ivBackground);
        vScrim = findViewById(R.id.vScrim);
        brandBadge = findViewById(R.id.brandBadge);
        tvBrandName = findViewById(R.id.tvBrandName);
        navPillBar = findViewById(R.id.navPillBar);
        tabHome = findViewById(R.id.tabHome);
        tabInputs = findViewById(R.id.tabInputs);
        tabThemes = findViewById(R.id.tabThemes);
        tabTools = findViewById(R.id.tabTools);
        tabSettings = findViewById(R.id.tabSettings);
        textClock = findViewById(R.id.textClock);

        bottomSection = findViewById(R.id.bottomSection);
        tvInputStatus = findViewById(R.id.tvInputStatus);
        dockContainer = findViewById(R.id.dockContainer);
        dockRecyclerView = findViewById(R.id.dockRecyclerView);
        btnAllAppsChevron = findViewById(R.id.btnAllAppsChevron);

        toolsOverlay = findViewById(R.id.toolsOverlay);
        tvToolsTitle = findViewById(R.id.tvToolsTitle);
        toolCalibrator = findViewById(R.id.toolCalibrator);
        toolBoot = findViewById(R.id.toolBoot);
        toolParental = findViewById(R.id.toolParental);
        ivToolCalibrator = findViewById(R.id.ivToolCalibrator);
        ivToolBoot = findViewById(R.id.ivToolBoot);
        ivToolParental = findViewById(R.id.ivToolParental);
        tvToolCalibrator = findViewById(R.id.tvToolCalibrator);
        tvToolBoot = findViewById(R.id.tvToolBoot);
        tvToolParental = findViewById(R.id.tvToolParental);

        themesOverlay = findViewById(R.id.themesOverlay);
        tvThemesTitle = findViewById(R.id.tvThemesTitle);
        themesRecyclerView = findViewById(R.id.themesRecyclerView);

        inputsOverlay = findViewById(R.id.inputsOverlay);
        tvInputsTitle = findViewById(R.id.tvInputsTitle);
        tvNoInputs = findViewById(R.id.tvNoInputs);
        inputsRecyclerView = findViewById(R.id.inputsRecyclerView);

        settingsOverlay = findViewById(R.id.settingsOverlay);
        tvSettingsTitle = findViewById(R.id.tvSettingsTitle);
        btnSettingToggleBadge = findViewById(R.id.btnSettingToggleBadge);
        btnSettingDefaultLauncher = findViewById(R.id.btnSettingDefaultLauncher);
        btnSettingResetDock = findViewById(R.id.btnSettingResetDock);
        btnSettingSystemSettings = findViewById(R.id.btnSettingSystemSettings);
        btnSettingClose = findViewById(R.id.btnSettingClose);

        drawerOverlay = findViewById(R.id.drawerOverlay);
        tvDrawerTitle = findViewById(R.id.tvDrawerTitle);
        tvDrawerHint = findViewById(R.id.tvDrawerHint);
        drawerRecyclerView = findViewById(R.id.drawerRecyclerView);
    }

    private void setupRecyclerViews() {
        dockRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        dockAdapter = new DockAdapter(appRepo, currentTheme, new DockAdapter.Listener() {
            @Override
            public void onAppClick(AppInfo app) {
                launchApp(app);
            }

            @Override
            public void onAppLongPress(AppInfo app) {
                togglePinApp(app);
            }

            @Override
            public void onPressDownFromDock() {
                openDrawer();
            }
        });
        dockRecyclerView.setAdapter(dockAdapter);

        drawerRecyclerView.setLayoutManager(new GridLayoutManager(this, 6));
        drawerAdapter = new DrawerAdapter(appRepo, currentTheme, new DrawerAdapter.Listener() {
            @Override
            public void onAppClick(AppInfo app) {
                launchApp(app);
            }

            @Override
            public void onAppLongPress(AppInfo app) {
                togglePinApp(app);
            }
        });
        drawerRecyclerView.setAdapter(drawerAdapter);

        themesRecyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        themeAdapter = new ThemeAdapter(currentTheme, spec -> {
            prefs.setThemeId(spec.id);
            applyTheme(spec);
        });
        themesRecyclerView.setAdapter(themeAdapter);

        inputsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        inputAdapter = new InputAdapter(currentTheme, new InputAdapter.Listener() {
            @Override
            public void onSwitch(InputManagerHelper.InputItem item) {
                boolean ok = InputManagerHelper.switchToInput(MainActivity.this, item, prefs);
                updateInputStatusLabel();
                if (!ok) {
                    Toast.makeText(MainActivity.this, "Switched active input: " + item.displayName, Toast.LENGTH_SHORT).show();
                }
                closeAllOverlays();
            }

            @Override
            public void onRename(InputManagerHelper.InputItem item) {
                showRenameInputDialog(item);
            }

            @Override
            public void onHide(InputManagerHelper.InputItem item) {
                prefs.hideInput(item.id);
                refreshInputsList();
            }
        });
        inputsRecyclerView.setAdapter(inputAdapter);
    }

    private void setupClickListeners() {
        tabHome.setOnClickListener(v -> closeAllOverlays());
        tabInputs.setOnClickListener(v -> openInputsOverlay());
        tabThemes.setOnClickListener(v -> toggleOverlay(themesOverlay, themesRecyclerView));
        tabTools.setOnClickListener(v -> verifyPinIfNeeded(() -> toggleOverlay(toolsOverlay, toolCalibrator)));
        tabSettings.setOnClickListener(v -> verifyPinIfNeeded(() -> toggleOverlay(settingsOverlay, btnSettingToggleBadge)));

        btnAllAppsChevron.setOnClickListener(v -> openDrawer());

        // TV Tools popup actions (3 unique tools)
        toolCalibrator.setOnClickListener(v -> {
            closeAllOverlays();
            startActivity(new Intent(this, DisplayCalibratorActivity.class));
        });
        toolBoot.setOnClickListener(v -> showBootSettingsDialog());
        toolParental.setOnClickListener(v -> showParentalDialog());

        // Settings popup actions (Launcher preferences only)
        btnSettingToggleBadge.setOnClickListener(v -> {
            boolean next = !prefs.isShowBrandBadge();
            prefs.setShowBrandBadge(next);
            updateBrandBadgeVisibility();
            updateSettingsLabels();
        });
        btnSettingDefaultLauncher.setOnClickListener(v -> openDefaultLauncherSettings());
        btnSettingResetDock.setOnClickListener(v -> {
            prefs.resetPinnedPackages();
            populateDefaultPinnedIfNeeded();
            refreshAppLists();
            Toast.makeText(this, "Dock favorites reset", Toast.LENGTH_SHORT).show();
        });
        btnSettingSystemSettings.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            } catch (Exception e) {
                Toast.makeText(this, "Cannot open system settings", Toast.LENGTH_SHORT).show();
            }
        });
        btnSettingClose.setOnClickListener(v -> closeAllOverlays());
    }

    private void openDefaultLauncherSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_HOME_SETTINGS));
        } catch (Exception e) {
            try {
                Intent chooser = new Intent(Intent.ACTION_MAIN);
                chooser.addCategory(Intent.CATEGORY_HOME);
                startActivity(Intent.createChooser(chooser, "Select Default Home Launcher"));
            } catch (Exception ex) {
                Toast.makeText(this, "Open System Settings > Apps > Default Apps", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void applyTheme(ThemeManager.ThemeSpec theme) {
        this.currentTheme = theme;
        ivBackground.setImageResource(theme.backdropRes);
        vScrim.setBackgroundColor(theme.scrimColor);

        tvBrandName.setTextColor(theme.textColor);
        textClock.setTextColor(theme.textColor);
        tvInputStatus.setTextColor(theme.subtextColor);
        btnAllAppsChevron.setTextColor(theme.subtextColor);
        ThemeManager.attachFocusAnimation(btnAllAppsChevron, theme, 12f, true);

        navPillBar.setBackground(ThemeManager.createGlassShape(this, theme.dockBgColor, theme.borderColor, 26f, 1f));
        dockContainer.setBackground(ThemeManager.createGlassShape(this, theme.dockBgColor, theme.borderColor, 28f, 1f));
        ThemeManager.clipToRoundedCorners(dockContainer, 28f);

        toolsOverlay.setBackground(ThemeManager.createGlassShape(this, theme.popupBgColor, theme.borderColor, 22f, 1f));
        themesOverlay.setBackground(ThemeManager.createGlassShape(this, theme.popupBgColor, theme.borderColor, 22f, 1f));
        inputsOverlay.setBackground(ThemeManager.createGlassShape(this, theme.popupBgColor, theme.borderColor, 22f, 1f));
        settingsOverlay.setBackground(ThemeManager.createGlassShape(this, theme.popupBgColor, theme.borderColor, 22f, 1f));
        drawerOverlay.setBackground(ThemeManager.createGlassShape(this, theme.popupBgColor, theme.borderColor, 22f, 1f));

        TextView[] tabs = {tabHome, tabInputs, tabThemes, tabTools, tabSettings};
        for (TextView tab : tabs) {
            tab.setTextColor(theme.textColor);
            ThemeManager.attachFocusAnimation(tab, theme, 16f, true);
        }

        tvToolsTitle.setTextColor(theme.textColor);
        tvToolCalibrator.setTextColor(theme.textColor);
        tvToolBoot.setTextColor(theme.textColor);
        tvToolParental.setTextColor(theme.textColor);
        ivToolCalibrator.setColorFilter(theme.textColor);
        ivToolBoot.setColorFilter(theme.textColor);
        ivToolParental.setColorFilter(theme.textColor);
        ThemeManager.attachFocusAnimation(toolCalibrator, theme, 16f, false);
        ThemeManager.attachFocusAnimation(toolBoot, theme, 16f, false);
        ThemeManager.attachFocusAnimation(toolParental, theme, 16f, false);

        tvThemesTitle.setTextColor(theme.textColor);
        tvInputsTitle.setTextColor(theme.textColor);
        tvNoInputs.setTextColor(theme.subtextColor);
        tvSettingsTitle.setTextColor(theme.textColor);
        tvDrawerTitle.setTextColor(theme.textColor);
        tvDrawerHint.setTextColor(theme.subtextColor);

        TextView[] settingBtns = {
                btnSettingToggleBadge,
                btnSettingDefaultLauncher,
                btnSettingResetDock,
                btnSettingSystemSettings,
                btnSettingClose
        };
        for (TextView btn : settingBtns) {
            btn.setTextColor(theme.textColor);
            ThemeManager.attachFocusAnimation(btn, theme, 14f, false);
        }

        dockAdapter.updateTheme(theme);
        drawerAdapter.updateTheme(theme);
        themeAdapter.updateActiveTheme(theme);
        inputAdapter.updateTheme(theme);
        updateSettingsLabels();
    }

    private void updateBrandBadgeVisibility() {
        brandBadge.setVisibility(prefs.isShowBrandBadge() ? View.VISIBLE : View.INVISIBLE);
    }

    private void updateSettingsLabels() {
        btnSettingToggleBadge.setText("Top-Left Brand Badge: " + (prefs.isShowBrandBadge() ? "Visible" : "Hidden"));
    }

    private void updateInputStatusLabel() {
        tvInputStatus.setText(prefs.getActiveInputLabel());
    }

    private void loadApps() {
        appRepo.loadInstalledApps(apps -> {
            allInstalledApps.clear();
            allInstalledApps.addAll(apps);
            populateDefaultPinnedIfNeeded();
            refreshAppLists();
        });
    }

    private void populateDefaultPinnedIfNeeded() {
        if (!prefs.isPinnedInitialized() && !allInstalledApps.isEmpty()) {
            List<String> defaults = new ArrayList<>();
            for (int i = 0; i < Math.min(MAX_DOCK_APPS, allInstalledApps.size()); i++) {
                defaults.add(allInstalledApps.get(i).packageName);
            }
            prefs.setPinnedPackages(defaults);
        }
    }

    private void refreshAppLists() {
        Set<String> hidden = prefs.getHiddenPackages();
        Map<String, AppInfo> byPkg = new HashMap<>();
        List<AppInfo> visibleDrawer = new ArrayList<>();

        for (AppInfo app : allInstalledApps) {
            byPkg.put(app.packageName, app);
            if (!hidden.contains(app.packageName)) {
                visibleDrawer.add(app);
            }
        }

        List<String> pinnedPkgs = prefs.getPinnedPackages();
        List<AppInfo> dockApps = new ArrayList<>();
        for (String pkg : pinnedPkgs) {
            AppInfo info = byPkg.get(pkg);
            if (info != null && !hidden.contains(pkg)) {
                dockApps.add(info);
            }
        }

        dockAdapter.setItems(dockApps);
        drawerAdapter.setItems(visibleDrawer, pinnedPkgs);
    }

    private void togglePinApp(AppInfo app) {
        boolean pinned = prefs.togglePinnedPackage(app.packageName, MAX_DOCK_APPS);
        refreshAppLists();
        Toast.makeText(this,
                pinned ? ("Pinned " + app.label + " to Dock") : ("Unpinned " + app.label),
                Toast.LENGTH_SHORT).show();
    }

    private void launchApp(AppInfo app) {
        Intent intent = appRepo.getLaunchIntent(app.packageName);
        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            try {
                startActivity(intent);
                return;
            } catch (Exception ignored) {
            }
        }
        Toast.makeText(this, "Unable to launch " + app.label, Toast.LENGTH_SHORT).show();
    }

    private void openDrawer() {
        closeAllOverlays();
        bottomSection.setVisibility(View.GONE);
        drawerOverlay.setVisibility(View.VISIBLE);
        drawerRecyclerView.post(drawerRecyclerView::requestFocus);
    }

    private void openInputsOverlay() {
        refreshInputsList();
        toggleOverlay(inputsOverlay, inputsRecyclerView);
    }

    private void refreshInputsList() {
        List<InputManagerHelper.InputItem> inputs = InputManagerHelper.getVisibleInputs(this, prefs);
        if (inputs.isEmpty()) {
            tvNoInputs.setVisibility(View.VISIBLE);
            inputsRecyclerView.setVisibility(View.GONE);
        } else {
            tvNoInputs.setVisibility(View.GONE);
            inputsRecyclerView.setVisibility(View.VISIBLE);
            inputAdapter.setItems(inputs);
        }
    }

    private void toggleOverlay(View overlay, View focusTarget) {
        boolean wasVisible = overlay.getVisibility() == View.VISIBLE;
        closeAllOverlays();
        if (!wasVisible) {
            overlay.setVisibility(View.VISIBLE);
            if (focusTarget != null) {
                focusTarget.post(focusTarget::requestFocus);
            }
        }
    }

    private boolean isAnyOverlayOpen() {
        return toolsOverlay.getVisibility() == View.VISIBLE
                || themesOverlay.getVisibility() == View.VISIBLE
                || inputsOverlay.getVisibility() == View.VISIBLE
                || settingsOverlay.getVisibility() == View.VISIBLE
                || drawerOverlay.getVisibility() == View.VISIBLE;
    }

    private void closeAllOverlays() {
        toolsOverlay.setVisibility(View.GONE);
        themesOverlay.setVisibility(View.GONE);
        inputsOverlay.setVisibility(View.GONE);
        settingsOverlay.setVisibility(View.GONE);
        drawerOverlay.setVisibility(View.GONE);
        bottomSection.setVisibility(View.VISIBLE);
        dockRecyclerView.requestFocus();
    }

    private void showRenameInputDialog(InputManagerHelper.InputItem item) {
        EditText et = new EditText(this);
        et.setText(item.displayName);
        et.setSingleLine(true);

        new AlertDialog.Builder(this)
                .setTitle("Rename Input")
                .setView(et)
                .setPositiveButton("Save", (d, w) -> {
                    String name = et.getText().toString().trim();
                    if (!TextUtils.isEmpty(name)) {
                        prefs.setCustomInputName(item.id, name);
                        refreshInputsList();
                    }
                })
                .setNeutralButton("Restore Hidden", (d, w) -> {
                    prefs.unhideAllInputs();
                    refreshInputsList();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showBootSettingsDialog() {
        boolean enabled = prefs.isBootEnabled();
        String currentTarget = prefs.getBootTargetPackage();
        String targetName = "BaazTV Launcher (Home)";
        for (AppInfo app : allInstalledApps) {
            if (app.packageName.equals(currentTarget)) {
                targetName = app.label;
                break;
            }
        }

        String[] options = {
                (enabled ? "Disable" : "Enable") + " Launch on Boot",
                "Default Boot Target: " + targetName
        };

        new AlertDialog.Builder(this)
                .setTitle("Launch on Boot")
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        prefs.setBootEnabled(!enabled);
                        Toast.makeText(this,
                                !enabled ? "Launch on Boot enabled" : "Launch on Boot disabled",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        showBootTargetPicker();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showBootTargetPicker() {
        List<String> labels = new ArrayList<>();
        List<String> pkgs = new ArrayList<>();
        labels.add("BaazTV Launcher (Home)");
        pkgs.add("");
        for (AppInfo app : allInstalledApps) {
            labels.add(app.label);
            pkgs.add(app.packageName);
        }

        new AlertDialog.Builder(this)
                .setTitle("Select Default Boot App")
                .setItems(labels.toArray(new String[0]), (d, which) -> {
                    prefs.setBootTargetPackage(pkgs.get(which));
                    prefs.setBootEnabled(true);
                    Toast.makeText(this, "Boot target set to " + labels.get(which), Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void verifyPinIfNeeded(Runnable onVerified) {
        if (!prefs.isParentalEnabled()) {
            onVerified.run();
            return;
        }
        EditText et = createPinEditText();
        new AlertDialog.Builder(this)
                .setTitle("Enter 4-Digit Parental PIN")
                .setView(et)
                .setPositiveButton("Unlock", (d, w) -> {
                    if (prefs.getParentalPin().equals(et.getText().toString().trim())) {
                        onVerified.run();
                    } else {
                        Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showParentalDialog() {
        boolean locked = prefs.isParentalEnabled();
        String[] options = {
                locked ? "Disable Parental PIN Lock" : "Set 4-Digit Parental PIN",
                "Hide / Unhide Apps in Drawer"
        };

        new AlertDialog.Builder(this)
                .setTitle("Parental & Clean Mode")
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        if (locked) {
                            prefs.setParentalEnabled(false);
                            Toast.makeText(this, "Parental lock disabled", Toast.LENGTH_SHORT).show();
                        } else {
                            showSetPinDialog();
                        }
                    } else {
                        showHideAppsDialog();
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void showSetPinDialog() {
        EditText et = createPinEditText();
        new AlertDialog.Builder(this)
                .setTitle("Set 4-Digit PIN")
                .setView(et)
                .setPositiveButton("Save", (d, w) -> {
                    String pin = et.getText().toString().trim();
                    if (pin.length() == 4) {
                        prefs.setParentalPin(pin);
                        prefs.setParentalEnabled(true);
                        Toast.makeText(this, "Parental PIN enabled", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Please enter exactly 4 digits", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showHideAppsDialog() {
        if (allInstalledApps.isEmpty()) {
            Toast.makeText(this, "No apps loaded yet", Toast.LENGTH_SHORT).show();
            return;
        }
        Set<String> hidden = prefs.getHiddenPackages();
        String[] names = new String[allInstalledApps.size()];
        boolean[] checked = new boolean[allInstalledApps.size()];
        for (int i = 0; i < allInstalledApps.size(); i++) {
            AppInfo app = allInstalledApps.get(i);
            names[i] = app.label;
            checked[i] = hidden.contains(app.packageName);
        }

        new AlertDialog.Builder(this)
                .setTitle("Hide Apps (Clean Mode)")
                .setMultiChoiceItems(names, checked, (d, which, isChecked) -> {
                    String pkg = allInstalledApps.get(which).packageName;
                    if (isChecked) {
                        hidden.add(pkg);
                    } else {
                        hidden.remove(pkg);
                    }
                })
                .setPositiveButton("Apply", (d, w) -> {
                    prefs.setHiddenPackages(hidden);
                    refreshAppLists();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private EditText createPinEditText() {
        EditText et = new EditText(this);
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD);
        et.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        et.setHint("4-digit PIN");
        return et;
    }

    @Override
    public void onBackPressed() {
        if (isAnyOverlayOpen()) {
            closeAllOverlays();
            return;
        }
        // Launcher root ignores Back so it doesn't exit to nothing
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        appRepo.shutdown();
    }
}
