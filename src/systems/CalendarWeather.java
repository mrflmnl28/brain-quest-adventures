package systems;

/**
 * Seasons, day-of-season calendar, and deterministic daily weather engine
 * modeled on Stardew Valley's Season & WeatherCondition systems
 * (REA ref: StardewValley.Season, StardewValley.GameData.LocationContexts.WeatherCondition).
 */
public class CalendarWeather {
    public static final int SPRING = 0;
    public static final int SUMMER = 1;
    public static final int AUTUMN = 2;
    public static final int WINTER = 3;
    public static final int DAYS_PER_SEASON = 14;

    public static final int WEATHER_SUNNY = 0;
    public static final int WEATHER_RAINY = 1;
    public static final int WEATHER_STORMY = 2;

    public static final String[] SEASON_NAMES = {"Spring", "Summer", "Autumn", "Winter"};
    public static final String[] WEATHER_NAMES = {"Sunny", "Rainy", "Stormy"};

    public int year = 1;
    public int season = SPRING;
    public int dayOfSeason = 1;
    public int weather = WEATHER_SUNNY;
    public int tomorrowWeather = WEATHER_SUNNY;

    public CalendarWeather() {
        reset();
    }

    public void reset() {
        year = 1;
        season = SPRING;
        dayOfSeason = 1;
        weather = WEATHER_SUNNY;
        tomorrowWeather = computeDeterministicWeather(year, season, 2);
    }

    /** Advances calendar by 1 day and rolls weather deterministically. */
    public void advanceOneDay() {
        dayOfSeason++;
        if (dayOfSeason > DAYS_PER_SEASON) {
            dayOfSeason = 1;
            season++;
            if (season > WINTER) {
                season = SPRING;
                year++;
            }
        }
        weather = tomorrowWeather;
        int nextDay = dayOfSeason + 1;
        int nextSeason = season;
        int nextYear = year;
        if (nextDay > DAYS_PER_SEASON) {
            nextDay = 1;
            nextSeason = (season + 1) % 4;
            if (nextSeason == SPRING) nextYear++;
        }
        tomorrowWeather = computeDeterministicWeather(nextYear, nextSeason, nextDay);
    }

    public boolean isRainy() {
        return weather == WEATHER_RAINY || weather == WEATHER_STORMY;
    }

    public String getSeasonName() {
        return SEASON_NAMES[Math.max(0, Math.min(3, season))];
    }

    public String getWeatherName() {
        return WEATHER_NAMES[Math.max(0, Math.min(2, weather))];
    }

    public String getHudLabel() {
        return getSeasonName() + " " + dayOfSeason + " · " + getWeatherName();
    }

    public static int computeDeterministicWeather(int yr, int ssn, int day) {
        // Day 1 of Spring Year 1 is always sunny; Winter does not rain (snow/sunny).
        if (yr == 1 && ssn == SPRING && day == 1) {
            return WEATHER_SUNNY;
        }
        if (ssn == WINTER) {
            return WEATHER_SUNNY;
        }
        int hash = Math.abs(yr * 97 + ssn * 31 + day * 13 + 7) % 10;
        if (ssn == SUMMER && hash == 0) {
            return WEATHER_STORMY;
        }
        if (hash == 1 || hash == 2) {
            return WEATHER_RAINY;
        }
        return WEATHER_SUNNY;
    }

    public String serialize() {
        return year + "," + season + "," + dayOfSeason + "," + weather + "," + tomorrowWeather;
    }

    public void deserialize(String data) {
        reset();
        if (data == null || data.isBlank()) return;
        String[] p = data.split(",");
        try {
            if (p.length >= 5) {
                year = Math.max(1, Integer.parseInt(p[0].trim()));
                season = Math.max(0, Math.min(3, Integer.parseInt(p[1].trim())));
                dayOfSeason = Math.max(1, Math.min(DAYS_PER_SEASON, Integer.parseInt(p[2].trim())));
                weather = Math.max(0, Math.min(2, Integer.parseInt(p[3].trim())));
                tomorrowWeather = Math.max(0, Math.min(2, Integer.parseInt(p[4].trim())));
            }
        } catch (NumberFormatException ignored) {
            reset();
        }
    }
}
