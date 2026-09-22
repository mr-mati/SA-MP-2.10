package xyz.mr_mati.MegaCity.game;

import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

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
    public native void reloadSettings();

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

    private void showTab()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isScoreboardVisible.setValue(true);
            }
        });
    }

    private void hideTab()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isScoreboardVisible.setValue(false);
            }
        });
    }

    private void clearTab()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.playersList.setValue(new java.util.ArrayList<xyz.mr_mati.MegaCity.game.ui.compose.PlayerScoreItem>());
            }
        });
    }

    private void setTab(int id, String name, int score, int ping)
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



    private void showLoadingScreen()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isLoadingVisible.setValue(true);
            }
        });
    }

    private void hideLoadingScreen()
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

    public void exitGame(){
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(false);

        finishAndRemoveTask();
        System.exit(0);
    }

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

    private void showKeyboard()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isKeyboardVisible.setValue(true);
            }
        });
    }

    private void hideKeyboard()
    {
        runOnUiThread(() -> {
            if (mGameOverlayManager != null) {
                mGameOverlayManager.isKeyboardVisible.setValue(false);
            }
        });
    }

    private void showEditObject()
    {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mAttachEdit.show();
            }
        });
    }

    private void hideEditObject()
    {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                mAttachEdit.hide();
            }
        });
    }

    private void checkAndRequestStoragePermissions() {
        try {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                if (!android.os.Environment.isExternalStorageManager()) {
                    try {
                        android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                        intent.setData(android.net.Uri.parse("package:" + getPackageName()));
                        startActivity(intent);
                    } catch (Exception e) {
                        android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                        startActivity(intent);
                    }
                }
            } else if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                if (checkSelfPermission(android.Manifest.permission.READ_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED ||
                    checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{
                        android.Manifest.permission.READ_EXTERNAL_STORAGE,
                        android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                    }, 1001);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "checkAndRequestStoragePermissions error: " + e.getMessage());
        }
    }

    public static java.io.File getGameStorageDir(android.content.Context context) {
        // Candidate 1: App's external files dir (/storage/emulated/0/Android/data/xyz.mr_mati.MegaCity/files/)
        java.io.File extFilesDir = context.getExternalFilesDir(null);
        if (extFilesDir != null) {
            java.io.File test1 = new java.io.File(extFilesDir, "TEXT/AMERICAN.GXT");
            java.io.File test2 = new java.io.File(extFilesDir, "text/american.gxt");
            java.io.File test3 = new java.io.File(extFilesDir, "data/gta.dat");
            java.io.File test4 = new java.io.File(extFilesDir, "SAMP");
            if (test1.exists() || test2.exists() || test3.exists() || test4.exists()) {
                return extFilesDir;
            }
        }

        // Candidate 2: App's Android data dir (/storage/emulated/0/Android/data/xyz.mr_mati.MegaCity/)
        java.io.File androidDataDir = new java.io.File("/storage/emulated/0/Android/data/" + context.getPackageName());
        if (androidDataDir.exists()) {
            java.io.File test1 = new java.io.File(androidDataDir, "TEXT/AMERICAN.GXT");
            java.io.File test2 = new java.io.File(androidDataDir, "text/american.gxt");
            java.io.File test3 = new java.io.File(androidDataDir, "data/gta.dat");
            java.io.File test4 = new java.io.File(androidDataDir, "SAMP");
            if (test1.exists() || test2.exists() || test3.exists() || test4.exists()) {
                return androidDataDir;
            }
        }

        // Candidate 3: Internal storage /storage/emulated/0/GTA/
        java.io.File gtaDir = new java.io.File("/storage/emulated/0/GTA");
        if (gtaDir.exists()) {
            java.io.File test1 = new java.io.File(gtaDir, "TEXT/AMERICAN.GXT");
            java.io.File test2 = new java.io.File(gtaDir, "text/american.gxt");
            java.io.File test3 = new java.io.File(gtaDir, "data/gta.dat");
            java.io.File test4 = new java.io.File(gtaDir, "SAMP");
            if (test1.exists() || test2.exists() || test3.exists() || test4.exists()) {
                return gtaDir;
            }
        }

        // Candidate 4: Internal storage /storage/emulated/0/SAMP/
        java.io.File sampDir = new java.io.File("/storage/emulated/0/SAMP");
        if (sampDir.exists()) {
            return sampDir;
        }

        // Default Fallback
        if (extFilesDir != null && extFilesDir.exists()) {
            return extFilesDir;
        }
        return gtaDir;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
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
                wini.put("client", "host", "5.42.223.2");
                wini.put("client", "port", 7777);
                wini.put("client", "version", "0.8.2.1");
                wini.put("client", "name", "User_" + (int)(Math.random() * 10000));
                wini.store();
            } else {
                org.ini4j.Wini wini = new org.ini4j.Wini(settingsFile);
                wini.put("client", "host", "5.42.223.2");
                wini.put("client", "port", 7777);
                wini.put("client", "version", "0.8.2.1");
                if (wini.get("client", "name") == null || wini.get("client", "name").isEmpty()) {
                    wini.put("client", "name", "User_" + (int)(Math.random() * 10000));
                }
                wini.store();
            }

            java.io.File[] fontDirs = new java.io.File[] {
                new java.io.File(gtaSampDir, "fonts"),
                new java.io.File("/storage/emulated/0/SAMP/fonts")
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

        super.onCreate(savedInstanceState);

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

        try {
            initializeSAMP();
        } catch (UnsatisfiedLinkError e5) {
            Log.e(TAG, e5.getMessage());
        }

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
        super.onDestroy();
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

