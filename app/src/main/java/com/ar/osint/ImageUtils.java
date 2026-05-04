package com.ar.osint;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.widget.ImageView;
import java.io.File;

public class ImageUtils {

    public static Bitmap getCircularBitmap(Bitmap bitmap) {
        if (bitmap == null) return null;

        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int size = Math.min(width, height);

        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);

        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setFilterBitmap(true); // Better quality
        paint.setDither(true);
        paint.setShader(new BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));

        float center = size / 2f;
        float radius = size / 2f;
        canvas.drawCircle(center, center, radius, paint);

        return output;
    }

    public static void setCircularImage(ImageView imageView, Bitmap bitmap) {
        if (bitmap == null) {
            imageView.setImageResource(R.drawable.ic_avatar);
            return;
        }

        Bitmap circularBitmap = getCircularBitmap(bitmap);
        imageView.setImageBitmap(circularBitmap);
    }

    public static void setCircularImageFromPath(ImageView imageView, String path) {
        if (path == null || path.isEmpty()) {
            imageView.setImageResource(R.drawable.ic_avatar);
            return;
        }

        File file = new File(path);
        if (!file.exists()) {
            imageView.setImageResource(R.drawable.ic_avatar);
            return;
        }

        try {
            // First try with sample size for large images
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inSampleSize = 1;
            options.inPreferredConfig = Bitmap.Config.RGB_565;

            Bitmap bitmap = BitmapFactory.decodeFile(path, options);
            if (bitmap != null) {
                setCircularImage(imageView, bitmap);
                // Recycle bitmap to save memory (but don't recycle if it's being used elsewhere)
                // bitmap.recycle();
            } else {
                imageView.setImageResource(R.drawable.ic_avatar);
            }
        } catch (OutOfMemoryError e) {
            e.printStackTrace();
            // Try with larger sample size
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inSampleSize = 2;
                Bitmap bitmap = BitmapFactory.decodeFile(path, options);
                if (bitmap != null) {
                    setCircularImage(imageView, bitmap);
                } else {
                    imageView.setImageResource(R.drawable.ic_avatar);
                }
            } catch (Exception ex) {
                imageView.setImageResource(R.drawable.ic_avatar);
            }
        } catch (Exception e) {
            e.printStackTrace();
            imageView.setImageResource(R.drawable.ic_avatar);
        }
    }
}
