package pt.photoframe;

import java.util.Calendar;
import java.util.Random;

final class ChristmasSchedule {
    static final int SEASONAL = 1;
    static final int ALWAYS = 2;
    static final int NONE = 0;
    static final int CHRISTMAS = 1;
    static final int KINGS = 2;
    static final int DEFAULT_MODE = SEASONAL;
    static final int SCENES = 3;
    static final int DURATION_MS = 6500;
    private static final int[] MIN_SECONDS = {30, 60, 180};
    private static final int[] MAX_SECONDS = {60, 120, 300};

    static int season(int mode, Calendar now) {
        if (mode != SEASONAL && mode != ALWAYS) return NONE;
        int month = now.get(Calendar.MONTH);
        int day = now.get(Calendar.DAY_OF_MONTH);
        if (month == Calendar.JANUARY && day >= 7 && day <= 13) return KINGS;
        if (mode == ALWAYS || month == Calendar.DECEMBER ||
                (month == Calendar.JANUARY && day <= 6)) return CHRISTMAS;
        return NONE;
    }

    static int level(int value) {
        return Math.max(0, Math.min(2, value));
    }

    static int delayMs(int frequency, Random random) {
        int level = level(frequency);
        return 1000 * (MIN_SECONDS[level] + random.nextInt(MAX_SECONDS[level] - MIN_SECONDS[level] + 1));
    }

    static int nextScene(int previous, Random random) {
        if (previous < 0) return random.nextInt(SCENES);
        int choice = random.nextInt(SCENES - 1);
        return choice >= previous ? choice + 1 : choice;
    }
}
