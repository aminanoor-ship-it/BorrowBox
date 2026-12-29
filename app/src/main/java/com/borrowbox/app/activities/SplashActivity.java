package com.borrowbox.app.activities;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import com.borrowbox.app.databinding.ActivitySplashBinding;

/** Shows the logo while the database opens, then goes to Home or Login. */
@SuppressLint("CustomSplashScreen") // The brief asks for a splash screen with the app name.
public class SplashActivity extends BaseActivity {

    private static final long MIN_VISIBLE_MS = 1200;
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setScreen(ActivitySplashBinding.inflate(getLayoutInflater()));
        long shownAt = SystemClock.uptimeMillis();
        run(() -> repository.getUser(userId()) != null, signedIn -> {
            Class<?> next = signedIn ? HomeActivity.class : LoginActivity.class;
            handler.postAtTime(() -> {
                startActivity(new Intent(this, next));
                finish();
            }, shownAt + MIN_VISIBLE_MS);
        });
    }

    @Override
    protected boolean hasDarkTop() {
        return true;
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
