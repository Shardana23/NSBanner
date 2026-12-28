package io.github.shardana23.nsbanner;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.content.ActivityNotFoundException;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.StatusBarManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.quicksettings.TileService;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.function.Consumer;

/**
 * NSBanner: one switch for the Android system heads-up notification banners.
 *
 * The UI follows the system language (Italian on Italian devices, English
 * otherwise), the system light/dark mode and, on Android 12+, the Material You
 * wallpaper palette. It draws edge-to-edge on Android 15.
 *
 * Changing the global setting requires WRITE_SECURE_SETTINGS, a development
 * permission that must be granted once over ADB:
 *   adb shell pm grant io.github.shardana23.nsbanner android.permission.WRITE_SECURE_SETTINGS
 */
public class MainActivity extends Activity
        implements CompoundButton.OnCheckedChangeListener, View.OnClickListener,
        View.OnApplyWindowInsetsListener {

    private static final String TEST_CHANNEL_ID = "banner_test";
    private static final int TEST_NOTIFICATION_ID = 1001;
    private static final int REQUEST_POST_NOTIFICATIONS = 101;

    private Switch mSwitch;
    private TextView mStatusBadge;
    private TextView mStatusDetail;
    private View mErrorPanel;
    private Button mTileButton;

    /** Guards the listener while we programmatically sync the switch with the setting. */
    private boolean mUpdatingSwitch;

    private ContentObserver mSettingObserver;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        applyEdgeToEdge();
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.root);
        root.setOnApplyWindowInsetsListener(this);

        mSwitch = findViewById(R.id.switch_banners);
        mStatusBadge = findViewById(R.id.status_badge);
        mStatusDetail = findViewById(R.id.status_detail);
        mErrorPanel = findViewById(R.id.error_panel);
        mTileButton = findViewById(R.id.btn_tile);

        mSwitch.setOnCheckedChangeListener(this);
        findViewById(R.id.btn_test).setOnClickListener(this);
        mTileButton.setOnClickListener(this);
        findViewById(R.id.btn_support).setOnClickListener(this);
        findViewById(R.id.btn_copy).setOnClickListener(this);
        findViewById(R.id.btn_retry).setOnClickListener(this);

        // The "add tile" API exists from Android 13.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            mTileButton.setVisibility(View.GONE);
        }

        mSettingObserver = new SettingObserver(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        getContentResolver().registerContentObserver(
                Settings.Global.getUriFor(SettingsRepository.HEADS_UP_KEY),
                false, mSettingObserver);
        refreshUi();
        requestTileRefresh();
    }

    @Override
    protected void onPause() {
        getContentResolver().unregisterContentObserver(mSettingObserver);
        super.onPause();
    }

    // ---------------------------------------------------------------------
    // Edge-to-edge (Android 15 enforces it for apps targeting SDK 35)
    // ---------------------------------------------------------------------

    @SuppressWarnings("deprecation")
    private void applyEdgeToEdge() {
        Window window = getWindow();
        View decor = window.getDecorView();
        window.setStatusBarColor(Color.TRANSPARENT);
        window.setNavigationBarColor(Color.TRANSPARENT);
        window.setNavigationBarContrastEnforced(false);

        boolean lightTheme = getResources().getBoolean(R.bool.light_theme);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(lightTheme ? mask : 0, mask);
            }
        } else {
            int flags = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
            if (lightTheme) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                        | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            decor.setSystemUiVisibility(flags);
        }
    }

    @Override
    public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
        int left;
        int top;
        int right;
        int bottom;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Insets bars = insets.getInsets(
                    WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            left = bars.left;
            top = bars.top;
            right = bars.right;
            bottom = bars.bottom;
        } else {
            left = insets.getSystemWindowInsetLeft();
            top = insets.getSystemWindowInsetTop();
            right = insets.getSystemWindowInsetRight();
            bottom = insets.getSystemWindowInsetBottom();
        }
        view.setPadding(left, top, right, bottom);
        return insets;
    }

    // ---------------------------------------------------------------------
    // State
    // ---------------------------------------------------------------------

    private void refreshUi() {
        boolean enabled = SettingsRepository.areBannersEnabled(this);
        boolean permitted = SettingsRepository.hasWritePermission(this);
        bindState(enabled);
        mSwitch.setEnabled(permitted);
        mErrorPanel.setVisibility(permitted ? View.GONE : View.VISIBLE);
    }

    /** Updates every visual element without writing to Settings. */
    private void bindState(boolean enabled) {
        mUpdatingSwitch = true;
        mSwitch.setChecked(enabled);
        mUpdatingSwitch = false;

        mStatusBadge.setText(enabled ? R.string.status_on : R.string.status_off);
        mStatusDetail.setText(enabled ? R.string.detail_on : R.string.detail_off);

        mStatusBadge.setTextColor(getColor(
                enabled ? R.color.pill_on_text : R.color.pill_off_text));
        if (mStatusBadge.getBackground() instanceof GradientDrawable) {
            GradientDrawable pill = (GradientDrawable) mStatusBadge.getBackground().mutate();
            pill.setColor(getColor(enabled ? R.color.pill_on_bg : R.color.pill_off_bg));
        }
    }

    @Override
    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
        if (mUpdatingSwitch) {
            return;
        }
        applyBannerSetting(isChecked);
    }

    private void applyBannerSetting(boolean enabled) {
        if (!SettingsRepository.hasWritePermission(this)) {
            bindState(SettingsRepository.areBannersEnabled(this));
            mErrorPanel.setVisibility(View.VISIBLE);
            return;
        }
        boolean written = SettingsRepository.setBannersEnabled(this, enabled);
        boolean actual = SettingsRepository.areBannersEnabled(this);
        bindState(actual);
        mErrorPanel.setVisibility(View.GONE);
        if (!written || actual != enabled) {
            String reason = getString(R.string.permission_missing);
            Toast.makeText(this, getString(R.string.write_error, reason), Toast.LENGTH_LONG).show();
            return;
        }
        requestTileRefresh();
    }

    private void checkPermissionAgain() {
        boolean permitted = SettingsRepository.hasWritePermission(this);
        refreshUi();
        requestTileRefresh();
        Toast.makeText(this,
                permitted ? R.string.permission_granted : R.string.permission_missing,
                Toast.LENGTH_SHORT).show();
    }

    private void requestTileRefresh() {
        try {
            TileService.requestListeningState(this,
                    new ComponentName(this, BannerTileService.class));
        } catch (RuntimeException ignored) {
            // Some OEMs do not expose the tile service; nothing to refresh.
        }
    }

    // ---------------------------------------------------------------------
    // Clicks: test notification, Quick Settings tile, copy/check permission
    // ---------------------------------------------------------------------

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_test) {
            showTestNotification();
        } else if (id == R.id.btn_tile) {
            addQuickSettingsTile();
        } else if (id == R.id.btn_support) {
            openSupportPage();
        } else if (id == R.id.btn_copy) {
            copyGrantCommand();
        } else if (id == R.id.btn_retry) {
            checkPermissionAgain();
        }
    }

    /**
     * Opens the Buy Me a Coffee page in the browser. The app itself has no
     * INTERNET permission and never performs network requests.
     */
    private void openSupportPage() {
        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.support_url)));
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.support_open_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void showTestNotification() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},
                    REQUEST_POST_NOTIFICATIONS);
            return;
        }

        NotificationManager notificationManager = getSystemService(NotificationManager.class);
        if (notificationManager == null) {
            return;
        }

        NotificationChannel channel = new NotificationChannel(
                TEST_CHANNEL_ID,
                getString(R.string.test_channel_name),
                NotificationManager.IMPORTANCE_HIGH);
        channel.setDescription(getString(R.string.test_channel_desc));
        notificationManager.createNotificationChannel(channel);

        Intent openApp = new Intent(this, MainActivity.class);
        openApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent contentIntent = PendingIntent.getActivity(this, 1, openApp,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Notification notification = new Notification.Builder(this, TEST_CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_bell)
                .setContentTitle(getString(R.string.test_title))
                .setContentText(getString(R.string.test_text))
                .setStyle(new Notification.BigTextStyle().bigText(getString(R.string.test_text)))
                .setPriority(Notification.PRIORITY_HIGH)
                .setCategory(Notification.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(contentIntent)
                .build();

        notificationManager.notify(TEST_NOTIFICATION_ID, notification);
        int message = SettingsRepository.areBannersEnabled(this)
                ? R.string.test_sent
                : R.string.test_sent_banners_off;
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode != REQUEST_POST_NOTIFICATIONS) {
            return;
        }
        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            showTestNotification();
        } else {
            Toast.makeText(this, R.string.test_permission_denied, Toast.LENGTH_LONG).show();
        }
    }

    private void addQuickSettingsTile() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return;
        }
        StatusBarManager statusBarManager = getSystemService(StatusBarManager.class);
        if (statusBarManager == null) {
            Toast.makeText(this, R.string.tile_add_error, Toast.LENGTH_SHORT).show();
            return;
        }
        ComponentName component = new ComponentName(this, BannerTileService.class);
        Icon icon = Icon.createWithResource(this, R.drawable.ic_bell);
        statusBarManager.requestAddTileService(
                component,
                getString(R.string.tile_label),
                icon,
                getMainExecutor(),
                new TileAddCallback(this));
    }

    void onTileAddResult(int result) {
        int message;
        if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED) {
            message = R.string.tile_added;
        } else if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
            message = R.string.tile_already_added;
        } else if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_NOT_ADDED) {
            return;
        } else {
            message = R.string.tile_add_error;
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void copyGrantCommand() {
        ClipboardManager clipboard = getSystemService(ClipboardManager.class);
        if (clipboard == null) {
            return;
        }
        clipboard.setPrimaryClip(ClipData.newPlainText(
                getString(R.string.app_name), getString(R.string.grant_command)));
        // Android 13+ shows its own clipboard confirmation.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show();
        }
    }

    /** Keeps the UI in sync when the setting is changed outside this app. */
    private static final class SettingObserver extends ContentObserver {
        private final MainActivity mActivity;

        SettingObserver(MainActivity activity) {
            super(new Handler(Looper.getMainLooper()));
            mActivity = activity;
        }

        @Override
        public void onChange(boolean selfChange) {
            onChange(selfChange, null);
        }

        @Override
        public void onChange(boolean selfChange, Uri uri) {
            mActivity.refreshUi();
        }
    }

    /** Result callback for StatusBarManager.requestAddTileService (Android 13+). */
    private static final class TileAddCallback implements Consumer<Integer> {
        private final MainActivity mActivity;

        TileAddCallback(MainActivity activity) {
            mActivity = activity;
        }

        @Override
        public void accept(Integer result) {
            if (result != null && !mActivity.isFinishing()) {
                mActivity.onTileAddResult(result.intValue());
            }
        }
    }
}
