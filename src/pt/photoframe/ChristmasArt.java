package pt.photoframe;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;

final class ChristmasArt {
    private static final int RED = 0xffdb263d, DARK_RED = 0xff8c1429, WHITE = 0xfffff3de;
    private static final int SKIN = 0xffffba88, DARK = 0xff292234, GOLD = 0xffffca54;
    private static final int GREEN = 0xff239653, BROWN = 0xffac663d, CREAM = 0xffffd298;
    private static final float[] SIZES = {0.15f, 0.19f, 0.23f};
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private float opacity;

    void draw(Canvas c, int width, int height, int scene, long elapsed, int level) {
        float progress = elapsed / (float) ChristmasSchedule.DURATION_MS;
        float unit = Math.min(width * 0.38f, height * SIZES[level]) / 70f;
        opacity = (0.82f + 0.09f * level) * Math.min(1f, Math.min(progress, 1f - progress) * 12f);
        float stride = (float) Math.sin(elapsed * 0.018);
        c.save();
        if (scene == 0) {
            c.translate(-175 * unit + (width + 180 * unit) * progress,
                    height * (0.33f - 0.16f * progress) + stride * 4 * unit);
            c.scale(unit, unit);
            sleigh(c, elapsed);
        } else if (scene == 1) {
            c.translate(width * 0.5f - 78 * unit, height - 72 * unit);
            c.scale(unit, unit);
            wrapping(c, stride);
        } else {
            c.translate(-168 * unit + (width + 172 * unit) * progress, height - 78 * unit);
            c.scale(unit, unit);
            chase(c, stride);
        }
        c.restore();
    }

    private static final int[] ROBES = {0xffd63353, 0xff279c8c, 0xff7761cc};
    private static final int[] CAPES = {0xff921d48, 0xff166269, 0xff493a8a};
    private static final int[] FACES = {0xfff1b184, 0xffd6905f, 0xff9d604a};
    private static final int[] GIFTS = {0xffe5aa37, 0xffce8cff, 0xff71cfcf};

    void drawKings(Canvas c, int width, int height, int scene, long elapsed, int level) {
        float time = elapsed / 1000f;
        float progress = elapsed / (float) ChristmasSchedule.DURATION_MS;
        float unit = Math.min(width / 260f, height * SIZES[level] / 74f);
        opacity = (0.82f + 0.09f * level) * Math.min(1f, Math.min(progress, 1f - progress) * 16f);
        c.save();
        c.translate(width - 53 * unit, 49 * unit);
        c.scale(unit, unit);
        float ray = 18 + 3 * (float) Math.sin(time * 5);
        line(c, -ray, 0, ray, 0, 4, GOLD);
        line(c, 0, -ray - 5, 0, ray + 5, 4, GOLD);
        dot(c, 0, 0, 5, WHITE);
        star(c, -23, -17);
        star(c, 19, 15);
        c.restore();

        float lead = -38 + (width / unit + 254) * progress;
        for (int king = 2; king >= 0; king--) {
            float x = lead - king * 61;
            if (scene == 0 && king > 0) x += (10 + king) * Math.sin(time * 2 + king * 1.3);
            if (scene == 1 && king == 2) x -= 15 * (ease((time - 2) / .7f) - ease((time - 3.15f) / .8f));
            if (scene == 2 && king == 1) x -= 56 * (ease(time - 2) - ease((time - 3.35f) / 1.1f));
            boolean dropped = scene == 1 && king == 2 && time > 2.35f && time < 3.95f;
            boolean looking = scene == 2 && king == 1 && time > 2.05f && time < 3.35f;
            c.save();
            c.translate(x * unit, height - 8 * unit);
            c.scale(unit, unit);
            drawKing(c, king, time, dropped, looking);
            if (dropped) {
                float fall = (time - 2.35f) / 1.6f;
                float arc = (float) Math.sin(Math.PI * fall);
                c.translate(18 * arc, -67 + 60 * arc);
                c.rotate(720 * fall);
                crown(c);
            }
            c.restore();
        }
    }

    private static float ease(float t) {
        float bounded = Math.max(0, Math.min(1, t));
        return bounded * bounded * (3 - 2 * bounded);
    }

    private void drawKing(Canvas c, int king, float time, boolean dropped, boolean looking) {
        float stride = (float) Math.sin(time * (looking ? 11 : 16) + king * 2.1);
        c.save();
        c.translate(0, -4 * Math.abs(stride));
        triangle(c, -7, -48, -40, -29 + stride * 6, -7, -26, CAPES[king]);
        triangle(c, -8, -44, -35, -21 + stride * 6, -7, -27, CAPES[king]);
        kingLeg(c, -stride);
        kingLeg(c, stride);
        round(c, -13, -49, 15, -24, 5, ROBES[king]);
        line(c, -12, -28, 14, -28, 3, GOLD);
        oval(c, -10, -65, 12, -43, FACES[king]);
        oval(c, -7, -50, 11, -41, king == 0 ? WHITE : DARK);
        dot(c, 6, looking ? -58 : -54, 1.6f, DARK);
        dot(c, 11, looking ? -56 : -52, 3, FACES[king]);
        if (!dropped) {
            c.save();
            c.translate(0, -65);
            if (looking) c.rotate(-12);
            crown(c);
            c.restore();
        }
        float lift = 3 * Math.abs(stride);
        line(c, 6, -43, 17, -38 - lift, 6, ROBES[king]);
        gift(c, 17, -50 - lift, 15, 13, GIFTS[king]);
        c.restore();
    }

    private void kingLeg(Canvas c, float stride) {
        line(c, -2, -24, stride * 12, -15, 6, DARK);
        line(c, stride * 12, -15, stride * 21, -4, 6, DARK);
        line(c, stride * 21, -4, stride * 21 + 7, -4, 5, DARK);
    }

    private void crown(Canvas c) {
        rect(c, -9, 0, 9, 6, GOLD);
        triangle(c, -9, 3, -11, -5, -3, 2, GOLD);
        triangle(c, -5, 3, 0, -8, 5, 3, GOLD);
        triangle(c, 3, 2, 11, -5, 9, 3, GOLD);
        dot(c, 0, 3, 2, RED);
    }

    private void sleigh(Canvas c, long elapsed) {
        for (int i = 0; i < 4; i++) {
            float x = 57 - i * 17 - (elapsed % 260) / 26f;
            star(c, x, 37 + i % 2 * 17);
        }
        gift(c, 73, 24, 31, 28, GREEN);
        rect(c, 83, 32, 156, 58, DARK_RED);
        rect(c, 87, 35, 153, 54, RED);
        c.save();
        c.translate(120, 6);
        santaHead(c);
        c.restore();
        round(c, 111, 26, 148, 46, 9, RED);
        line(c, 143, 35, 157, 22, 7, RED);
        dot(c, 157, 21, 4, SKIN);
        line(c, 88, 57, 91, 65, 3, GOLD);
        line(c, 147, 55, 144, 65, 3, GOLD);
        line(c, 76, 65, 151, 65, 4, GOLD);
        line(c, 151, 65, 160, 60, 4, GOLD);
        line(c, 160, 60, 163, 53, 4, GOLD);
    }

    private void wrapping(Canvas c, float sway) {
        elf(c, 32, 29, sway, 1);
        elf(c, 127, 31, -sway, -1);
        gift(c, 3, 48, 24, 21, RED);
        gift(c, 56, 37, 43, 31, GREEN);
        gift(c, 129, 55, 24, 14, RED);
        float ribbonX = 77 + sway * 6;
        line(c, 77, 37, ribbonX - 10, 27, 3, GOLD);
        line(c, ribbonX - 10, 27, ribbonX + 9, 24, 3, GOLD);
        line(c, ribbonX + 9, 24, 77, 37, 3, GOLD);
        round(c, 104, 54, 115, 69, 3, 0xff658653);
        rect(c, 107, 48, 112, 57, 0xff658653);
        rect(c, 105, 59, 114, 65, CREAM);
        star(c, 46, 8 + sway * 3);
        star(c, 140, 10 - sway * 3);
    }

    private void elf(Canvas c, float x, float y, float sway, int direction) {
        c.save();
        c.translate(x, y);
        c.scale(direction, 1);
        c.rotate(12 * sway);
        round(c, -10, 9, 12, 36, 6, GREEN);
        line(c, 5, 15, 27, 16 + sway * 7, 7, GREEN);
        dot(c, 27, 16 + sway * 7, 4, SKIN);
        triangle(c, -18, -7, -7, -4, -8, 6, SKIN);
        dot(c, 0, 1, 11, SKIN);
        dot(c, 5, 1, 1.6f, DARK);
        dot(c, 3, 6, 3, 0xffef766c);
        triangle(c, -13, -5, 12, -5, -7, -23, GREEN);
        dot(c, -7, -23, 3, GOLD);
        c.restore();
    }

    private void chase(Canvas c, float stride) {
        c.save();
        c.translate(33, 24 + Math.abs(stride) * 4);
        c.rotate(12);
        santaHead(c);
        oval(c, -14, 11, 14, 36, SKIN);
        line(c, -7, 18, -15 - stride * 9, 27, 6, SKIN);
        line(c, 7, 16, 20 + stride * 7, 18, 6, SKIN);
        line(c, -5, 33, -7 + stride * 12, 51, 6, SKIN);
        line(c, 5, 33, 7 - stride * 12, 51, 6, SKIN);
        line(c, -7 + stride * 12, 51, -1 + stride * 12, 51, 6, DARK);
        line(c, 7 - stride * 12, 51, 13 - stride * 12, 51, 6, DARK);
        round(c, -13, 29, 13, 40, 4, WHITE);
        dot(c, 0, 34, 2, RED);
        c.restore();

        c.save();
        c.translate(103, 48 - Math.abs(stride) * 7);
        line(c, -17, -3, -25, -9, 5, CREAM);
        for (int i = 0; i < 4; i++) {
            float x = -13 + i * 9;
            float kick = (i % 2 == 0 ? stride : -stride) * 10;
            line(c, x, 4, x + kick, 20, 4, BROWN);
            dot(c, x + kick, 20, 2.5f, DARK);
        }
        oval(c, -20, -11, 23, 11, BROWN);
        line(c, 15, -4, 26, -19, 11, BROWN);
        oval(c, 20, -27, 42, -13, BROWN);
        dot(c, 40, -18, 4, RED);
        dot(c, 32, -23, 1.7f, DARK);
        line(c, 25, -25, 19, -40, 2.5f, CREAM);
        line(c, 20, -35, 14, -37, 2.5f, CREAM);
        line(c, 31, -26, 32, -39, 2.5f, CREAM);
        line(c, 32, -34, 37, -38, 2.5f, CREAM);
        c.restore();
    }

    private void santaHead(Canvas c) {
        dot(c, 0, 7, 11, WHITE);
        oval(c, -8, -7, 10, 9, SKIN);
        dot(c, 5, 0, 1.5f, DARK);
        dot(c, 10, 4, 3, SKIN);
        oval(c, -7, 5, 10, 14, WHITE);
        triangle(c, -12, -4, 11, -4, -8, -21, RED);
        dot(c, -8, -21, 4, WHITE);
        line(c, -12, -4, 11, -4, 5, WHITE);
    }

    private void gift(Canvas c, float x, float y, float w, float h, int color) {
        round(c, x, y, x + w, y + h, 3, color);
        rect(c, x + w / 2 - 2, y, x + w / 2 + 2, y + h, GOLD);
        rect(c, x, y + 5, x + w, y + 8, GOLD);
    }

    private void star(Canvas c, float x, float y) {
        line(c, x - 3, y, x + 3, y, 1.5f, GOLD);
        line(c, x, y - 3, x, y + 3, 1.5f, GOLD);
    }

    private void color(int color) {
        paint.setColor(color);
        paint.setAlpha(Math.round(255 * opacity));
    }

    private void dot(Canvas c, float x, float y, float r, int color) {
        color(color);
        c.drawCircle(x, y, r, paint);
    }

    private void oval(Canvas c, float l, float t, float r, float b, int color) {
        color(color);
        c.drawOval(l, t, r, b, paint);
    }

    private void rect(Canvas c, float l, float t, float r, float b, int color) {
        color(color);
        c.drawRect(l, t, r, b, paint);
    }

    private void round(Canvas c, float l, float t, float r, float b, float radius, int color) {
        color(color);
        c.drawRoundRect(l, t, r, b, radius, radius, paint);
    }

    private void line(Canvas c, float x, float y, float endX, float endY, float width, int color) {
        color(color);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeWidth(width);
        c.drawLine(x, y, endX, endY, paint);
    }

    private void triangle(Canvas c, float x1, float y1, float x2, float y2,
                          float x3, float y3, int color) {
        color(color);
        path.rewind();
        path.moveTo(x1, y1);
        path.lineTo(x2, y2);
        path.lineTo(x3, y3);
        path.close();
        c.drawPath(path, paint);
    }
}
