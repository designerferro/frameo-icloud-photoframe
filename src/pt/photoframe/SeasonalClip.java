package pt.photoframe;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Movie;
import android.graphics.Paint;
import android.graphics.RectF;

import java.io.IOException;
import java.io.InputStream;

final class SeasonalClip {
    private static final String[] RESTORATION = {
            "40-conjurados.gif", "miguel-de-vasconcelos.gif", "filipa-de-vilhena.gif"
    };
    private static final String[] CARNIVAL = {"carro-alegorico.gif", "bombos-e-cabecudos.gif"};
    private static final float[] SIZES = {0.88f, 0.95f, 1.0f};
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final RectF bounds = new RectF();
    private Movie movie;
    private Bitmap frame;
    private Canvas softwareCanvas;

    boolean open(AssetManager assets, int season, int scene) {
        close();
        String[] filenames = season == ChristmasSchedule.RESTORATION ? RESTORATION : CARNIVAL;
        // ACCESS_BUFFER keeps the compressed asset available to Android's GIF decoder.
        try (InputStream stream = assets.open("seasonal/" + filenames[scene], AssetManager.ACCESS_BUFFER)) {
            movie = Movie.decodeStream(stream);
        } catch (IOException e) {
            return false;
        }
        if (movie == null || movie.width() <= 0 || movie.height() <= 0) {
            movie = null;
            return false;
        }
        if (frame == null) {
            frame = Bitmap.createBitmap(movie.width(), movie.height(), Bitmap.Config.ARGB_8888);
            softwareCanvas = new Canvas(frame);
        }
        return true;
    }

    void draw(Canvas target, int w, int h, int elapsed, int level) {
        if (movie == null) return;
        movie.setTime(Math.min(elapsed, Math.max(0, movie.duration() - 1)));
        frame.eraseColor(Color.TRANSPARENT);
        movie.draw(softwareCanvas, 0, 0);
        float scale = Math.min(w / (float) frame.getWidth(), h / (2f * frame.getHeight())) * SIZES[level];
        float width = scale * frame.getWidth();
        float height = scale * frame.getHeight();
        float margin = (w - width) * 0.5f;
        bounds.set(margin, h - height, margin + width, h);
        float fade = Math.min(1f, Math.min(elapsed, ChristmasSchedule.DURATION_MS - elapsed) / 450f);
        paint.setAlpha(Math.round((209 + 23 * level) * fade));
        target.drawBitmap(frame, null, bounds, paint);
    }

    void close() {
        movie = null;
    }
}
