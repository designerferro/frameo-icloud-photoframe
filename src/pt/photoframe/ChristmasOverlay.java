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
    private final SeasonalClip clip = new SeasonalClip();
    private final Runnable begin = this::beginScene;
    private final Runnable finish = this::finishScene;
    private boolean scheduled;
    private int previous = -1;
    private int previousSeason;
    private int scene;
    private int sceneSeason;
    private int demoSeason;
    private int demoIndex;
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

    private int currentSeason() {
        return ChristmasSchedule.enabledSeason(
                preferences.getInt("christmasMode", ChristmasSchedule.DEFAULT_MODE), Calendar.getInstance(),
                preferences.getInt("enabledSeasons", ChristmasSchedule.ALL_ENABLED));
    }

    void refresh() {
        if (!showingPhoto()) {
            if (getVisibility() == VISIBLE) stop();
            else {
                activity.ui.removeCallbacks(begin);
                scheduled = false;
            }
            return;
        }
        if (scheduled || getVisibility() == VISIBLE) return;
        if (demoSeason != ChristmasSchedule.NONE) {
            activity.ui.removeCallbacks(activity.advance);
            scheduled = activity.ui.post(begin);
        } else if (preferences.getInt("christmasMode", ChristmasSchedule.DEFAULT_MODE) != 0) {
            int delay = currentSeason() == ChristmasSchedule.NONE ? 60_000 :
                    ChristmasSchedule.delayMs(preferences.getInt("christmasFrequency", 1), random);
            scheduled = activity.ui.postDelayed(begin, delay);
        }
    }

    void demo(int season) {
        stop();
        demoSeason = season;
        demoIndex = 0;
        refresh();
    }

    boolean demoPlaying() {
        return demoSeason != ChristmasSchedule.NONE && getVisibility() == VISIBLE;
    }

    void videoStarted() {
        if (demoIndex > 0 || demoSeason == ChristmasSchedule.NONE) stop();
    }

    void stop() {
        boolean resumePhotos = demoSeason != ChristmasSchedule.NONE && demoIndex > 0;
        activity.ui.removeCallbacks(begin);
        activity.ui.removeCallbacks(finish);
        scheduled = false;
        demoSeason = ChristmasSchedule.NONE;
        demoIndex = 0;
        hideScene();
        if (resumePhotos && activity.video.getVisibility() != VISIBLE) activity.schedulePhoto();
    }

    private void hideScene() {
        setVisibility(GONE);
        clip.close();
    }

    private void beginScene() {
        scheduled = false;
        if (!showingPhoto()) {
            if (demoIndex > 0) stop();
            return;
        }
        if (demoSeason != ChristmasSchedule.NONE) {
            sceneSeason = demoSeason;
            scene = demoIndex++;
        } else {
            sceneSeason = currentSeason();
            if (sceneSeason == ChristmasSchedule.NONE) {
                refresh();
                return;
            }
            if (previousSeason != sceneSeason) previous = -1;
            previousSeason = sceneSeason;
            scene = ChristmasSchedule.nextScene(sceneSeason, previous, random);
            previous = scene;
        }
        if (usesClip() && !clip.open(activity.getAssets(), sceneSeason, scene)) {
            finishScene();
            return;
        }
        started = SystemClock.uptimeMillis();
        setVisibility(VISIBLE);
        invalidate();
        activity.ui.postDelayed(finish, ChristmasSchedule.DURATION_MS);
    }

    private void finishScene() {
        hideScene();
        if (demoSeason != ChristmasSchedule.NONE &&
                demoIndex >= ChristmasSchedule.sceneCount(demoSeason)) stop();
        refresh();
    }

    private boolean usesClip() {
        return sceneSeason == ChristmasSchedule.RESTORATION || sceneSeason == ChristmasSchedule.CARNIVAL;
    }

    @Override protected void onDraw(Canvas canvas) {
        int elapsed = (int) (SystemClock.uptimeMillis() - started);
        if (elapsed >= ChristmasSchedule.DURATION_MS) return;
        int level = ChristmasSchedule.level(preferences.getInt("christmasIntensity", 0));
        if (usesClip()) {
            clip.draw(canvas, getWidth(), getHeight(), elapsed, level);
            postInvalidateDelayed(100);
        } else {
            if (sceneSeason == ChristmasSchedule.KINGS) {
                art.drawKings(canvas, getWidth(), getHeight(), scene, elapsed, level);
            } else {
                art.draw(canvas, getWidth(), getHeight(), scene, elapsed, level);
            }
            postInvalidateDelayed(50);
        }
    }
}
