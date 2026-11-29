package pt.photoframe;

import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.os.SystemClock;
import android.view.View;
import java.util.Calendar;
import java.util.Random;

final class ChristmasOverlay extends View {
    private final MainActivity activity;
    private final SharedPreferences preferences;
    private final Random random = new Random();
    private final ChristmasArt art = new ChristmasArt();
    private final Runnable begin = this::beginScene;
    private final Runnable finish = () -> {
        setVisibility(GONE);
        refresh();
    };
    private boolean scheduled;
    private int previous = -1;
    private int sceneSeason;
    private long started;

    ChristmasOverlay(MainActivity activity) {
        super(activity);
        this.activity = activity;
        preferences = activity.preferences;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setVisibility(GONE);
    }

    private boolean showingPhoto() {
        return activity.resumed && activity.hasWindowFocus() &&
                activity.photo.getDrawable() != null && activity.placeholder.getVisibility() == GONE &&
                activity.video.getVisibility() != VISIBLE && !ScreenReceiver.sleeping(activity);
    }

    void refresh() {
        int mode = preferences.getInt("christmasMode", ChristmasSchedule.DEFAULT_MODE);
        if (mode == 0 || !showingPhoto()) {
            stop();
        } else if (!scheduled && getVisibility() != VISIBLE) {
            int delay = ChristmasSchedule.season(mode, Calendar.getInstance()) != ChristmasSchedule.NONE
                    ? ChristmasSchedule.delayMs(preferences.getInt("christmasFrequency", 1), random)
                    : 60_000;
            scheduled = activity.ui.postDelayed(begin, delay);
        }
    }

    void stop() {
        activity.ui.removeCallbacks(begin);
        activity.ui.removeCallbacks(finish);
        scheduled = false;
        setVisibility(GONE);
    }

    private void beginScene() {
        scheduled = false;
        int season = ChristmasSchedule.season(
                preferences.getInt("christmasMode", ChristmasSchedule.DEFAULT_MODE), Calendar.getInstance());
        if (!showingPhoto() || season == ChristmasSchedule.NONE) {
            refresh();
            return;
        }
        if (sceneSeason != season) previous = -1;
        sceneSeason = season;
        previous = ChristmasSchedule.nextScene(previous, random);
        started = SystemClock.uptimeMillis();
        setVisibility(VISIBLE);
        invalidate();
        activity.ui.postDelayed(finish, ChristmasSchedule.DURATION_MS);
    }

    @Override protected void onDraw(Canvas canvas) {
        long elapsed = SystemClock.uptimeMillis() - started;
        if (elapsed >= ChristmasSchedule.DURATION_MS) return;
        int level = ChristmasSchedule.level(preferences.getInt("christmasIntensity", 0));
        if (sceneSeason == ChristmasSchedule.KINGS) {
            art.drawKings(canvas, getWidth(), getHeight(), previous, elapsed, level);
        } else {
            art.draw(canvas, getWidth(), getHeight(), previous, elapsed, level);
        }
        postInvalidateDelayed(50);
    }
}
