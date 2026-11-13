package xyz.mr_mati.MegaCity.game;

import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import java.util.HashMap;
import java.util.Map;

import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.joom.paranoid.Obfuscate;
import xyz.mr_mati.MegaCity.game.ui.AttachEdit;
import xyz.mr_mati.MegaCity.game.ui.CustomKeyboard;
import xyz.mr_mati.MegaCity.game.ui.LoadingScreen;
import xyz.mr_mati.MegaCity.game.ui.dialog.DialogManager;
import xyz.mr_mati.MegaCity.launcher.util.SharedPreferenceCore;
import xyz.mr_mati.MegaCity.launcher.util.SignatureChecker;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import xyz.mr_mati.MegaCity.game.ui.compose.GameOverlayManager;

@Obfuscate
public class SAMP extends GTASA implements CustomKeyboard.InputListener, HeightProvider.HeightListener {
    private static final String TAG = "SAMP";
    private static SAMP instance;

    private CustomKeyboard mKeyboard;
    private DialogManager mDialog;
    private HeightProvider mHeightProvider;

    private AttachEdit mAttachEdit;
    private LoadingScreen mLoadingScreen;
    private GameOverlayManager mGameOverlayManager;

    public GameOverlayManager getGameOverlayManager() {
        return mGameOverlayManager;
    }

    public native void sendDialogResponse(int i, int i2, int i3, byte[] str);
    public native void sendKeyPress(int keyId);
    public native void sendPassengerEnter();
    public native void cycleNextWeapon();
    public native void reloadSettings();
    public native void setCustomHudEnabled(boolean enabled);
    public native void setVoiceRecording(boolean active);
    public native void setWaypoint(float x, float y);
    public native void clearWaypoint();
    public native float[] getGpsRoutePoints();
    public native float getPlayerHeading();
    public native float[] getRoadRoute(float startX, float startY, float targetX, float targetY);

    public static void clearTargetWaypoint() {
        if (instance != null) {
            try {
                instance.clearWaypoint();
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
    }

    public static float[] getActiveGpsRoute() {
        if (instance != null) {
            try {
                return instance.getGpsRoutePoints();
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
        return new float[0];
    }

    public static float[] getRoute(float startX, float startY, float targetX, float targetY) {
        if (instance != null) {
            try {
                return instance.getRoadRoute(startX, startY, targetX, targetY);
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
        return new float[0];
    }

    public static float getHeading() {
        if (instance != null) {
            try {
                return instance.getPlayerHeading();
            } catch (Throwable e) {
                e.printStackTrace();
            }
        }
        return 0.0f;
    }

    public void checkAndRequestAudioPermission() {
        if (androidx.core.content.ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            androidx.core.app.ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.RECORD_AUDIO}, 1002);
        }
    }

    public static SAMP getInstance() {
        return instance;
    }

    public void addChatMessage(String nick, String message) {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                long id = System.currentTimeMillis() + (long)(Math.random() * 10000);
                mGameOverlayManager.addChatMessage(id, nick, message);
            }
        });
    }

    public void setNearVehicle(boolean near) {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.setNearVehicle(near);
            }
        });
    }

    public void setInVehicle(boolean inVeh) {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.setInVehicle(inVeh);
            }
        });
    }

    public void updatePlayerStats(float health, float maxHealth, float armour, float breath, int money, int weaponId, int ammo, int inClip, boolean isHudVisible, float posX, float posY) {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.updatePlayerStats(health, maxHealth, armour, breath, money, weaponId, ammo, inClip, isHudVisible, posX, posY);
            }
        });
    }

    @androidx.annotation.Keep
    public void showTab()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isScoreboardVisible.setValue(true);
            }
        });
    }

    @androidx.annotation.Keep
    public void showMap()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isMapVisible.setValue(true);
            }
        });
    }

    @androidx.annotation.Keep
    public void hideMap()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isMapVisible.setValue(false);
            }
        });
    }

    @androidx.annotation.Keep
    public void hideTab()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isScoreboardVisible.setValue(false);
            }
        });
    }

    @androidx.annotation.Keep
    public void clearTab()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.playersList.setValue(new java.util.ArrayList<xyz.mr_mati.MegaCity.game.ui.compose.PlayerScoreItem>());
            }
        });
    }

    @androidx.annotation.Keep
    public void setTab(int id, String name, int score, int ping)
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                xyz.mr_mati.MegaCity.game.ui.compose.PlayerScoreItem item = new xyz.mr_mati.MegaCity.game.ui.compose.PlayerScoreItem(id, name, score, ping, false);
                java.util.List<xyz.mr_mati.MegaCity.game.ui.compose.PlayerScoreItem> currentList = mGameOverlayManager.playersList.getValue();
                java.util.List<xyz.mr_mati.MegaCity.game.ui.compose.PlayerScoreItem> newList = new java.util.ArrayList<>(currentList);
                newList.add(item);
                mGameOverlayManager.playersList.setValue(newList);
            }
        });
    }

    @androidx.annotation.Keep
    public void showLoadingScreen()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isLoadingVisible.setValue(true);
            }
        });
    }

    @androidx.annotation.Keep
    public void hideLoadingScreen()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isLoadingVisible.setValue(false);
            }
            if (mLoadingScreen != null) {
                mLoadingScreen.hide();
            }
        });
    }

    @androidx.annotation.Keep
    public void setPauseState(boolean pause) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (pause) {
                    mDialog.hideWithoutReset();
                    mAttachEdit.hideWithoutReset();
                }
                else {
                    if(mDialog.isShow)
                        mDialog.showWithOldContent();
                    if(mAttachEdit.isShow)
                        mAttachEdit.showWithoutReset();
                }
            }
        });
    }

    @androidx.annotation.Keep
    public void exitGame(){
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(false);

        finishAndRemoveTask();
        System.exit(0);
    }

    @androidx.annotation.Keep
    public void showDialog(int dialogId, int dialogTypeId, byte[] bArr, byte[] bArr2, byte[] bArr3, byte[] bArr4) {
        final String caption = new String(bArr, StandardCharsets.UTF_8);
        final String content = new String(bArr2, StandardCharsets.UTF_8);
        final String leftBtnText = new String(bArr3, StandardCharsets.UTF_8);
        final String rightBtnText = new String(bArr4, StandardCharsets.UTF_8);
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.showDialog(dialogId, dialogTypeId, caption, content, leftBtnText, rightBtnText);
            }
        });
    }

    public void sendDialogResponseCompose(int dialogId, int buttonId, int listItem, String inputText) {
        byte[] strBytes = inputText.getBytes(StandardCharsets.UTF_8);
        if (mDialog != null) {
            mDialog.sendDialogResponse(buttonId, dialogId, listItem, strBytes);
        }
    }

    private native void onInputEnd(byte[] str);
    @Override
    public void OnInputEnd(String str)
    {
        byte[] toReturn = str.getBytes(StandardCharsets.UTF_8);

        try {
            onInputEnd(toReturn);
        }
        catch (UnsatisfiedLinkError e5) {
            Log.e(TAG, e5.getMessage());
        }
    }

    @androidx.annotation.Keep
    public void showKeyboard()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isKeyboardVisible.setValue(true);
            }
        });
    }

    @androidx.annotation.Keep
    public void hideKeyboard()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isKeyboardVisible.setValue(false);
            }
        });
    }

    @androidx.annotation.Keep
    public void showEditObject()
    {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mAttachEdit.show();
            }
        });
    }

    @androidx.annotation.Keep
    public void hideEditObject()
    {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mAttachEdit.hide();
            }
        });
    }

    private void checkAndRequestStoragePermissions() {
        // Scoped Storage inside Android/data/xyz.mr_mati.MegaCity/files/ does not require runtime storage permissions
    }

    public static java.io.File getGameStorageDir(android.content.Context context) {
        // Enforce strict Scoped Storage (Android/data/<package_name>/files/)
        java.io.File extFilesDir = context.getExternalFilesDir(null);
        if (extFilesDir != null) {
            java.io.File customModsDir = new java.io.File(extFilesDir, "custom_mods");
            if (!customModsDir.exists()) {
                customModsDir.mkdirs();
            }
            return extFilesDir;
        }
        java.io.File internalFiles = new java.io.File(context.getFilesDir(), "");
        java.io.File customModsDir = new java.io.File(internalFiles, "custom_mods");
        if (!customModsDir.exists()) {
            customModsDir.mkdirs();
        }
        return internalFiles;
    }

    private boolean isGameDataValid() {
        java.io.File[] candidatePaths = new java.io.File[] {
            getExternalFilesDir(null),
            new java.io.File(getFilesDir(), "")
        };
        for (java.io.File dir : candidatePaths) {
            if (xyz.mr_mati.MegaCity.launcher.util.GameDataChecker.isGameDataValid(dir)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        if (!isGameDataValid()) {
            android.content.Intent intent = new android.content.Intent(this, xyz.mr_mati.MegaCity.launcher.MainActivity.class);
            intent.putExtra("MISSING_DATA", true);
            startActivity(intent);
            finish();
            return;
        }

        Log.i(TAG, "**** onCreate");

        checkAndRequestStoragePermissions();

        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                getWindow().getAttributes().layoutInDisplayCutoutMode =
                    android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                getWindow().setDecorFitsSystemWindows(false);
                android.view.WindowInsetsController controller = getWindow().getInsetsController();
                if (controller != null) {
                    controller.hide(android.view.WindowInsets.Type.statusBars() | android.view.WindowInsets.Type.navigationBars());
                    controller.setSystemBarsBehavior(android.view.WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                }
            } else {
                getWindow().getDecorView().setSystemUiVisibility(
                    android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                    | android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    | android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                );
            }
            getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
            getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
            getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
        } catch (Exception ignored) {}

        try {
            java.io.File activeStorageRoot = getGameStorageDir(this);
            java.io.File gtaSampDir = new java.io.File(activeStorageRoot, "SAMP");
            if (!gtaSampDir.exists()) {
                gtaSampDir.mkdirs();
            }
            java.io.File settingsFile = new java.io.File(gtaSampDir, "settings.ini");
            if (!settingsFile.exists()) {
                settingsFile.createNewFile();
                org.ini4j.Wini wini = new org.ini4j.Wini(settingsFile);
                wini.put("client", "version", xyz.mr_mati.MegaCity.launcher.config.Config.CLIENT_VERSION_NAME);
                wini.put("client", "name", "Mati_Mohammadi");
                wini.store();
            } else {
                org.ini4j.Wini wini = new org.ini4j.Wini(settingsFile);
                wini.put("client", "version", xyz.mr_mati.MegaCity.launcher.config.Config.CLIENT_VERSION_NAME);
                if (wini.get("client", "name") == null || wini.get("client", "name").isEmpty()) {
                    wini.put("client", "name", "Mati_Mohammadi");
                }
                wini.store();
            }

            java.io.File[] fontDirs = new java.io.File[] {
                new java.io.File(gtaSampDir, "fonts")
            };
            for (java.io.File fDir : fontDirs) {
                if (!fDir.exists()) fDir.mkdirs();
                java.io.File vazirTarget = new java.io.File(fDir, "Vazir.ttf");
                if (!vazirTarget.exists()) {
                    try (java.io.InputStream in = getAssets().open("Fonts/Vazir.ttf");
                         java.io.FileOutputStream out = new java.io.FileOutputStream(vazirTarget)) {
                        byte[] buffer = new byte[8192];
                        int read;
                        while ((read = in.read(buffer)) != -1) {
                            out.write(buffer, 0, read);
                        }
                        out.flush();
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting settings.ini or fonts: " + e.getMessage());
        }

        //if(!SignatureChecker.isSignatureValid(this, getPackageName()))
        //{
            //Toast.makeText(this, "Use original launcher! No remake", Toast.LENGTH_LONG).show();
            //return;
        //}

        mHeightProvider = new HeightProvider(this);
        mHeightProvider.setHeightListener(this);

        mKeyboard = new CustomKeyboard(this);

        mDialog = new DialogManager(this);

        mAttachEdit = new AttachEdit(this);

        mLoadingScreen = new LoadingScreen(this);

        mGameOverlayManager = new GameOverlayManager(this);

        instance = this;

        checkAndRequestAudioPermission();

        try {
            initializeSAMP();
        } catch (UnsatisfiedLinkError e5) {
            Log.e(TAG, e5.getMessage());
        }

        // Disabled Milad Tower loading to prevent SIGSEGV crashes
        /*
        new Thread(() -> {
            try {
                kotlinx.coroutines.BuildersKt.runBlocking(
                    kotlinx.coroutines.Dispatchers.getIO(),
                    (scope, continuation) -> AssetManager.INSTANCE.prepareMiladTower(this, 1440.0f, -800.0f, 120.0f, continuation)
                );
            } catch (Exception e) {
                Log.e(TAG, "Failed to prepare Milad Tower: " + e.getMessage());
            }
        }).start();
        */

    }

    private native void initializeSAMP();



    @Override
    public void onStart() {
        Log.i(TAG, "**** onStart");
        super.onStart();
    }

    @Override
    public void onRestart() {
        Log.i(TAG, "**** onRestart");
        super.onRestart();
    }

    @Override
    public void onResume() {
        Log.i(TAG, "**** onResume");
        super.onResume();
        if (mHeightProvider != null && getWindow() != null && getWindow().getDecorView() != null) {
            mHeightProvider.init(getWindow().getDecorView());
        }
    }

    public native void onEventBackPressed();

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        onEventBackPressed();
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if(keyCode == KeyEvent.KEYCODE_BACK)
        {
            onEventBackPressed();
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onPause() {
        Log.i(TAG, "**** onPause");
        super.onPause();
    }

    @Override
    public void onStop() {
        Log.i(TAG, "**** onStop");
        super.onStop();
    }

    @Override
    public void onDestroy() {
        Log.i(TAG, "**** onDestroy");
        stopUrlStream();
        super.onDestroy();
    }

    private static MediaPlayer mUrlMediaPlayer = null;

    public static void playUrlStream(String url) {
        try {
            stopUrlStream();
            if (url == null || url.trim().isEmpty()) return;

            mUrlMediaPlayer = new MediaPlayer();
            mUrlMediaPlayer.setAudioAttributes(
                new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            );

            Map<String, String> headers = new HashMap<>();
            headers.put("User-Agent", "Mozilla/5.0 (Android; Mobile) SAMP/0.3.7");
            android.content.Context ctx = instance;
            if (ctx != null) {
                mUrlMediaPlayer.setDataSource(ctx, Uri.parse(url), headers);
            } else {
                mUrlMediaPlayer.setDataSource(url);
            }

            mUrlMediaPlayer.setOnPreparedListener(mp -> {
                try {
                    mp.start();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            mUrlMediaPlayer.setOnErrorListener((mp, what, extra) -> {
                stopUrlStream();
                return true;
            });
            mUrlMediaPlayer.prepareAsync();
        } catch (Exception e) {
            e.printStackTrace();
            stopUrlStream();
        }
    }

    public static void stopUrlStream() {
        try {
            if (mUrlMediaPlayer != null) {
                if (mUrlMediaPlayer.isPlaying()) {
                    mUrlMediaPlayer.stop();
                }
                mUrlMediaPlayer.release();
                mUrlMediaPlayer = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            mUrlMediaPlayer = null;
        }
    }

    public static void setUrlStreamVolume(float volume) {
        try {
            if (mUrlMediaPlayer != null) {
                float vol = Math.max(0.0f, Math.min(1.0f, volume));
                mUrlMediaPlayer.setVolume(vol, vol);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onHeightChanged(int orientation, int height) {
        if (mGameOverlayManager != null) {
            float density = getResources().getDisplayMetrics().density;
            float heightDp = height / (density > 0 ? density : 1.0f);
            mGameOverlayManager.keyboardHeightDp.setValue(heightDp);
        }
    }
}

