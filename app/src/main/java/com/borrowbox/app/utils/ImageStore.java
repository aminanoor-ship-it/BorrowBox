package com.borrowbox.app.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.net.Uri;

import androidx.exifinterface.media.ExifInterface;

import com.borrowbox.app.R;
import com.borrowbox.app.database.RepositoryException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.UUID;

/** Copies picked photos into app storage, turned upright and shrunk to a sensible size. */
public final class ImageStore {

    private static final int MAX_SIDE = 1280;

    private ImageStore() {
    }

    /** @return the absolute path of the saved copy */
    public static String save(Context context, Uri source) throws RepositoryException {
        try {
            Bitmap bitmap = decode(context, source);
            File folder = new File(context.getFilesDir(), "images");
            if (!folder.isDirectory() && !folder.mkdirs()) {
                throw new IOException("Cannot create " + folder);
            }
            File file = new File(folder, UUID.randomUUID() + ".jpg");
            try (OutputStream out = new FileOutputStream(file)) {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 85, out);
            }
            return file.getAbsolutePath();
        } catch (IOException | SecurityException e) {
            throw new RepositoryException(R.string.error_image);
        }
    }

    public static void delete(String path) {
        if (path != null) {
            // A leftover file is harmless, so a failed delete needs no handling.
            //noinspection ResultOfMethodCallIgnored
            new File(path).delete();
        }
    }

    private static Bitmap decode(Context context, Uri source) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream in = open(context, source)) {
            BitmapFactory.decodeStream(in, null, options);
        }
        options.inSampleSize = sampleSize(options.outWidth, options.outHeight, MAX_SIDE);
        options.inJustDecodeBounds = false;
        Bitmap bitmap;
        try (InputStream in = open(context, source)) {
            bitmap = BitmapFactory.decodeStream(in, null, options);
        }
        if (bitmap == null) {
            throw new IOException("Not a readable image");
        }
        int degrees;
        try (InputStream in = open(context, source)) {
            degrees = new ExifInterface(in).getRotationDegrees();
        }
        float scale = Math.min(1f,
                (float) MAX_SIDE / Math.max(bitmap.getWidth(), bitmap.getHeight()));
        Matrix matrix = new Matrix();
        matrix.postScale(scale, scale);
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
    }

    static int sampleSize(int width, int height, int target) {
        int sample = 1;
        while (Math.max(width, height) / (sample * 2) >= target) {
            sample *= 2;
        }
        return sample;
    }

    private static InputStream open(Context context, Uri source) throws IOException {
        InputStream in = context.getContentResolver().openInputStream(source);
        if (in == null) {
            throw new IOException("Cannot open the picked image");
        }
        return in;
    }
}
