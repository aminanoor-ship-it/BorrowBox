package com.borrowbox.app.utils;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.VisibleForTesting;

import com.borrowbox.app.database.RepositoryException;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Runs data work off the main thread and brings the answer back to the screen that asked. Work runs
 * one task at a time in the order it was asked for, so an old search never replaces a newer one.
 */
public final class Async {

    public interface Task<T> {
        T run() throws RepositoryException;
    }

    public interface OnResult<T> {
        void accept(T result);
    }

    public interface OnError {
        /** @param messageRes a message that can be shown to the user */
        void accept(int messageRes);
    }

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static Executor executor = Executors.newSingleThreadExecutor();

    private Async() {
    }

    public static <T> void run(Activity activity, Task<T> task, OnResult<T> onResult,
                               OnError onError) {
        executor.execute(() -> {
            Runnable delivery;
            try {
                T result = task.run();
                delivery = () -> onResult.accept(result);
            } catch (RepositoryException e) {
                delivery = () -> onError.accept(e.messageRes);
            }
            Runnable deliver = delivery;
            MAIN.post(() -> {
                if (!activity.isDestroyed()) {
                    deliver.run();
                }
            });
        });
    }

    /** Lets tests run work straight away instead of waiting for another thread. */
    @VisibleForTesting
    public static void setExecutor(Executor testExecutor) {
        executor = testExecutor;
    }
}
