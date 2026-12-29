package com.borrowbox.app.utils;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.InsetDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import androidx.annotation.DrawableRes;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.core.content.ContextCompat;

import com.borrowbox.app.R;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Shows saved photos in image views, with a placeholder icon when there is no photo. */
public final class ImageLoader {

    private static final int TARGET_SIDE = 800;
    private static final ExecutorService DECODER = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final LruCache<String, Bitmap> CACHE =
            new LruCache<String, Bitmap>((int) (Runtime.getRuntime().maxMemory() / 8)) {
                @Override
                protected int sizeOf(String key, Bitmap value) {
                    return value.getByteCount();
                }
            };

    private ImageLoader() {
    }

    public static void showItem(ImageView view, String path, String category) {
        show(view, path, Categories.icon(category));
    }

    public static void showPerson(ImageView view, String path) {
        show(view, path, R.drawable.ic_profile);
    }

    private static void show(ImageView view, String path, @DrawableRes int placeholder) {
        // Rows are recycled: the tag says which photo the view is waiting for now.
        view.setTag(path);
        Bitmap cached = path == null ? null : CACHE.get(path);
        if (cached != null) {
            showPhoto(view, cached);
            return;
        }
        view.setScaleType(ImageView.ScaleType.FIT_CENTER);
        view.setImageTintList(ColorStateList.valueOf(
                ContextCompat.getColor(view.getContext(), R.color.placeholder_icon)));
        // The inset keeps the icon small inside a large tile.
        view.setImageDrawable(new InsetDrawable(
                AppCompatResources.getDrawable(view.getContext(), placeholder), 0.3f));
        if (path == null) {
            return;
        }
        DECODER.execute(() -> {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, options);
            options.inSampleSize =
                    ImageStore.sampleSize(options.outWidth, options.outHeight, TARGET_SIDE);
            options.inJustDecodeBounds = false;
            Bitmap bitmap = BitmapFactory.decodeFile(path, options);
            if (bitmap == null) {
                return;
            }
            CACHE.put(path, bitmap);
            MAIN.post(() -> {
                if (path.equals(view.getTag())) {
                    showPhoto(view, bitmap);
                }
            });
        });
    }

    private static void showPhoto(ImageView view, Bitmap bitmap) {
        view.setImageTintList(null);
        view.setScaleType(ImageView.ScaleType.CENTER_CROP);
        view.setImageBitmap(bitmap);
    }
}
