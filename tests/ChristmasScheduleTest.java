package pt.photoframe;

import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Random;

public final class ChristmasScheduleTest {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        Calendar november = new GregorianCalendar(2026, Calendar.NOVEMBER, 30, 23, 59);
        Calendar restoration = new GregorianCalendar(2026, Calendar.DECEMBER, 1);
        Calendar december = new GregorianCalendar(2026, Calendar.DECEMBER, 2);
        Calendar carnival = new GregorianCalendar(2027, Calendar.FEBRUARY, 9);
        Calendar marchCarnival = new GregorianCalendar(2025, Calendar.MARCH, 4);
        Calendar january = new GregorianCalendar(2027, Calendar.JANUARY, 6, 23, 59);
        Calendar kingsStart = new GregorianCalendar(2027, Calendar.JANUARY, 7);
        Calendar kingsEnd = new GregorianCalendar(2027, Calendar.JANUARY, 13, 23, 59);
        Calendar after = new GregorianCalendar(2027, Calendar.JANUARY, 14);
        int seasonal = ChristmasSchedule.DEFAULT_MODE;
        require(ChristmasSchedule.season(seasonal, november) == ChristmasSchedule.NONE,
                "Inactive through November");
        require(ChristmasSchedule.season(seasonal, december) == ChristmasSchedule.CHRISTMAS,
                "Christmas is enabled by default from December 2");
        require(ChristmasSchedule.season(seasonal, restoration) == ChristmasSchedule.RESTORATION,
                "Restoration takes priority on December 1");
        require(ChristmasSchedule.season(seasonal, carnival) == ChristmasSchedule.CARNIVAL &&
                ChristmasSchedule.season(seasonal, marchCarnival) == ChristmasSchedule.CARNIVAL,
                "Carnival Tuesday works in February and March");
        carnival.add(Calendar.DATE, -1);
        require(ChristmasSchedule.season(seasonal, carnival) == ChristmasSchedule.NONE,
                "Monday is outside Carnival Tuesday");
        carnival.add(Calendar.DATE, 2);
        require(ChristmasSchedule.season(seasonal, carnival) == ChristmasSchedule.NONE,
                "Wednesday is outside Carnival Tuesday");
        require(ChristmasSchedule.season(seasonal, january) == ChristmasSchedule.CHRISTMAS,
                "Christmas lasts through January 6");
        require(ChristmasSchedule.season(seasonal, kingsStart) == ChristmasSchedule.KINGS,
                "Kings start on January 7");
        require(ChristmasSchedule.season(seasonal, kingsEnd) == ChristmasSchedule.KINGS,
                "Kings last through January 13");
        require(ChristmasSchedule.season(seasonal, after) == ChristmasSchedule.NONE,
                "Returns to photos on January 14");
        require(ChristmasSchedule.season(0, december) == ChristmasSchedule.NONE &&
                ChristmasSchedule.season(0, kingsStart) == ChristmasSchedule.NONE,
                "Off disables both seasons");
        require(ChristmasSchedule.season(ChristmasSchedule.ALWAYS, after) == ChristmasSchedule.CHRISTMAS &&
                ChristmasSchedule.season(ChristmasSchedule.ALWAYS, kingsStart) == ChristmasSchedule.KINGS,
                "Year-round Christmas gives way to Kings week");
        Calendar[] dates = {december, kingsStart, restoration, marchCarnival};
        int[] seasons = {ChristmasSchedule.CHRISTMAS, ChristmasSchedule.KINGS,
                ChristmasSchedule.RESTORATION, ChristmasSchedule.CARNIVAL};
        for (int i = 0; i < seasons.length; i++) {
            int season = seasons[i];
            int flag = ChristmasSchedule.seasonFlag(season);
            int all = ChristmasSchedule.ALL_ENABLED;
            require(ChristmasSchedule.enabledSeason(seasonal, dates[i], all) == season,
                    "Every celebration is enabled by default");
            require(ChristmasSchedule.enabledSeason(seasonal, dates[i], flag) == season,
                    "Celebrations can be individually enabled");
            require(ChristmasSchedule.enabledSeason(seasonal, dates[i], all & ~flag) == ChristmasSchedule.NONE,
                    "Celebrations can be individually disabled");
            require(ChristmasSchedule.enabledSeason(0, dates[i], all) == ChristmasSchedule.NONE,
                    "Global off still takes precedence");
        }
        require(ChristmasSchedule.enabledSeason(ChristmasSchedule.ALWAYS, after,
                ChristmasSchedule.ALL_ENABLED & ~ChristmasSchedule.seasonFlag(ChristmasSchedule.CHRISTMAS))
                == ChristmasSchedule.NONE, "Year-round Christmas respects the Christmas checkbox");
        require(ChristmasSchedule.level(-1) == 0 && ChristmasSchedule.level(3) == 2,
                "Out-of-range levels are bounded");

        int[] low = {30_000, 60_000, 180_000};
        int[] high = {60_000, 120_000, 300_000};
        Random random = new Random(15);
        for (int season : new int[]{ChristmasSchedule.CHRISTMAS, ChristmasSchedule.KINGS,
                ChristmasSchedule.RESTORATION, ChristmasSchedule.CARNIVAL}) {
            boolean[] seen = new boolean[ChristmasSchedule.sceneCount(season)];
            int previous = -1;
            for (int i = 0; i < 1000; i++) {
                int scene = ChristmasSchedule.nextScene(season, previous, random);
                require(scene != previous, "Consecutive scenes differ");
                seen[scene] = true;
                previous = scene;
                for (int level = 0; level < low.length; level++) {
                    int delay = ChristmasSchedule.delayMs(level, random);
                    require(delay >= low[level] && delay <= high[level], "Delay within preset range");
                }
            }
            for (boolean selected : seen) require(selected, "Every scene appears");
        }
        System.out.println("Christmas schedule tests passed.");
    }
}
