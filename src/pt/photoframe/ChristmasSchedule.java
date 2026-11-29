package pt.photoframe;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Random;

final class ChristmasSchedule {
    static final int SEASONAL = 1;
    static final int ALWAYS = 2;
    static final int NONE = 0;
    static final int CHRISTMAS = 1;
    static final int KINGS = 2;
    static final int DEFAULT_MODE = SEASONAL;
    static final int RESTORATION = 3;
    static final int CARNIVAL = 4;
    static final int ALL_ENABLED = (1 << CARNIVAL) - 1;
    static final int DURATION_MS = 6500;
    private static final int[] MIN_SECONDS = {30, 60, 180};
    private static final int[] MAX_SECONDS = {60, 120, 300};

    static int seasonFlag(int season) {
        return 1 << (season - 1);
    }

    static int enabledSeason(int mode, Calendar now, int enabledSeasons) {
        int season = season(mode, now);
        return season != NONE && (enabledSeasons & seasonFlag(season)) != 0 ? season : NONE;
    }

    static int season(int mode, Calendar now) {
        if (mode != SEASONAL && mode != ALWAYS) return NONE;
        int month = now.get(Calendar.MONTH);
        int day = now.get(Calendar.DAY_OF_MONTH);
        if (month == Calendar.DECEMBER && day == 1) return RESTORATION;
        if (month == Calendar.JANUARY && day >= 7 && day <= 13) return KINGS;
        if (carnival(now)) return CARNIVAL;
        if (mode == ALWAYS || month == Calendar.DECEMBER ||
                (month == Calendar.JANUARY && day <= 6)) return CHRISTMAS;
        return NONE;
    }

    // Gregorian Easter (Meeus/Jones/Butcher). Carnival Tuesday is 47 days earlier.
    private static boolean carnival(Calendar now) {
        int month = now.get(Calendar.MONTH);
        if (month != Calendar.FEBRUARY && month != Calendar.MARCH) return false;
        int year = now.get(Calendar.YEAR);
        int golden = year % 19;
        int century = year / 100;
        int remainder = year % 100;
        int epact = (19 * golden + century - century / 4 -
                (century - (century + 8) / 25 + 1) / 3 + 15) % 30;
        int weekday = (32 + 2 * (century % 4) + 2 * (remainder / 4) - epact - remainder % 4) % 7;
        int correction = (golden + 11 * epact + 22 * weekday) / 451;
        int date = epact + weekday - 7 * correction + 114;
        Calendar carnival = new GregorianCalendar(now.getTimeZone());
        carnival.clear();
        carnival.set(year, date / 31 - 1, date % 31 + 1, 12, 0);
        carnival.add(Calendar.DATE, -47);
        return month == carnival.get(Calendar.MONTH) &&
                now.get(Calendar.DAY_OF_MONTH) == carnival.get(Calendar.DAY_OF_MONTH);
    }

    static int sceneCount(int season) {
        return season == CARNIVAL ? 2 : 3;
    }

    static int level(int value) {
        return Math.max(0, Math.min(2, value));
    }

    static int delayMs(int frequency, Random random) {
        int level = level(frequency);
        return 1000 * (MIN_SECONDS[level] + random.nextInt(MAX_SECONDS[level] - MIN_SECONDS[level] + 1));
    }

    static int nextScene(int season, int previous, Random random) {
        int count = sceneCount(season);
        if (previous < 0) return random.nextInt(count);
        int choice = random.nextInt(count - 1);
        return choice >= previous ? choice + 1 : choice;
    }
}
