package xyz.mr_mati.MegaCity.launcher;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import xyz.mr_mati.MegaCity.R;
import xyz.mr_mati.MegaCity.launcher.config.Config;
import xyz.mr_mati.MegaCity.launcher.util.SharedPreferenceCore;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class SplashActivity extends AppCompatActivity {

    private final String[] permissions = {
            "android.permission.READ_EXTERNAL_STORAGE",
            "android.permission.WRITE_EXTERNAL_STORAGE",
            "android.permission.RECORD_AUDIO"
    };

    public int mGpuType = 2;
    SharedPreferences prefs = null;
    AlertDialog.Builder builder;
    private boolean mNavigated = false;

    private final Handler mTimeoutHandler = new Handler(Looper.getMainLooper());
    private final Runnable mTimeoutRunnable = new Runnable() {
        @Override
        public void run() {
            navigateToMain();
        }
    };

    private synchronized void navigateToMain() {
        if (!mNavigated) {
            mNavigated = true;
            mTimeoutHandler.removeCallbacks(mTimeoutRunnable);
            Intent intent = new Intent(SplashActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private final ServiceConnection mConnection = new ServiceConnection() {
        public void onServiceConnected(ComponentName componentName, IBinder iBinder) {
            mService = new Messenger(iBinder);
            checkUpdate();
        }

        public void onServiceDisconnected(ComponentName componentName) {
            mService = null;
        }
    };

    public IncomingHandler mInHandler;
    public Messenger mMessenger;
    public Messenger mService;
    private boolean mIsBind;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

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
        } catch (Exception ignored) {}

        setContentView(R.layout.activity_splash);

        Config.currentContext = this;
        prefs = getSharedPreferences(getPackageName(), MODE_PRIVATE);
        builder = new AlertDialog.Builder(this);

        // Auto fallback timeout after 3 seconds to guarantee user enters launcher screen
        mTimeoutHandler.postDelayed(mTimeoutRunnable, 3000);

        mInHandler = new IncomingHandler();
        mMessenger = new Messenger(mInHandler);

        GLSurfaceView.Renderer mGlRenderer = new GLSurfaceView.Renderer() {
            @Override
            public void onSurfaceCreated(GL10 gl10, EGLConfig eglConfig) {
                try {
                    String glGetString = (gl10 != null) ? gl10.glGetString(GL10.GL_EXTENSIONS) : "";
                    String glGetString2 = (glGetString != null) ? glGetString : "";
                    if (glGetString2.contains("GL_IMG_texture_compression_pvrtc")) {
                        mGpuType = 3;
                    } else if (glGetString2.contains("GL_EXT_texture_compression_dxt1") || glGetString2.contains("GL_EXT_texture_compression_s3tc") || glGetString2.contains("GL_AMD_compressed_ATC_texture")) {
                        mGpuType = 1;
                    } else {
                        mGpuType = 2;
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            if (isPermissionsGranted()) {
                                mIsBind = bindService(new Intent(SplashActivity.this, UpdateService.class), mConnection, Context.BIND_AUTO_CREATE);
                            } else {
                                ActivityCompat.requestPermissions(SplashActivity.this, permissions, 1);
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            navigateToMain();
                        }
                    }
                });
            }

            @Override
            public void onSurfaceChanged(GL10 gl10, int i, int i1) {}

            @Override
            public void onDrawFrame(GL10 gl10) {}
        };

        try {
            ConstraintLayout gpuLayout = findViewById(R.id.gpu);
            if (gpuLayout != null) {
                GLSurfaceView mGlSurfaceView = new GLSurfaceView(this);
                mGlSurfaceView.setRenderer(mGlRenderer);
                gpuLayout.addView(mGlSurfaceView);
            }
        } catch (Exception e) {
            e.printStackTrace();
            navigateToMain();
        }
    }

    public class IncomingHandler extends Handler {
        public IncomingHandler() {
            super(Looper.getMainLooper());
        }

        @Override
        public void handleMessage(@NonNull Message msg) {
            super.handleMessage(msg);
            try {
                if (msg.what == 4) {
                    UpdateActivity.UpdateStatus valueOf = UpdateActivity.UpdateStatus.valueOf(msg.getData().getString("status", ""));
                    if (valueOf == UpdateActivity.UpdateStatus.Undefined) {
                        Message obtain = Message.obtain((Handler) null, 5);
                        obtain.replyTo = mMessenger;
                        if (mService != null) mService.send(obtain);
                    } else if (valueOf == UpdateActivity.UpdateStatus.CheckUpdate) {
                        Message obtain2 = Message.obtain((Handler) null, 4);
                        obtain2.replyTo = mMessenger;
                        if (mService != null) mService.send(obtain2);
                    }
                } else if (msg.what == 5) {
                    navigateToMain();
                }
            } catch (Exception e) {
                e.printStackTrace();
                navigateToMain();
            }
        }
    }

    public void checkUpdate() {
        try {
            Message obtain = Message.obtain((Handler) null, 0);
            obtain.getData().putInt("gputype", mGpuType);
            obtain.replyTo = mMessenger;
            if (mService != null) {
                mService.send(obtain);
            } else {
                navigateToMain();
            }
        } catch (Exception e) {
            e.printStackTrace();
            navigateToMain();
        }
    }

    public boolean isPermissionsGranted() {
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        try {
            mIsBind = bindService(new Intent(this, UpdateService.class), mConnection, Context.BIND_AUTO_CREATE);
        } catch (Exception e) {
            e.printStackTrace();
            navigateToMain();
        }
    }

    @Override
    public void onDestroy() {
        mTimeoutHandler.removeCallbacks(mTimeoutRunnable);
        super.onDestroy();
        if (mIsBind) {
            try {
                unbindService(mConnection);
            } catch (Exception e) {
                e.printStackTrace();
            }
            mIsBind = false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try {
            if (prefs.getBoolean("firstrun", true)) {
                new SharedPreferenceCore().setInt(getApplicationContext(), "FPS_LIMIT", 60);
                new SharedPreferenceCore().setInt(getApplicationContext(), "MESSAGE_COUNT", 6);
                new SharedPreferenceCore().setBoolean(getApplicationContext(), "AIM", false);
                new SharedPreferenceCore().setBoolean(getApplicationContext(), "MODIFIED_DATA", false);
                new SharedPreferenceCore().setBoolean(getApplicationContext(), "AML", false);
                new SharedPreferenceCore().setBoolean(getApplicationContext(), "CLEO", false);
                new SharedPreferenceCore().setBoolean(getApplicationContext(), "MLOADER", false);
                new SharedPreferenceCore().setInt(getApplicationContext(), "VERSION", 0);
                prefs.edit().putBoolean("firstrun", false).apply();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
