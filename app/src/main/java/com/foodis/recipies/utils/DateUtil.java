package com.foodis.recipies.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public final class DateUtil {   // date math and formatting for the meal planner dates are stored as midnight utc epoch millis which sidesteps timezone issues cuz two devices in different timezones picking march 9 both get the same long value and it also matches what MaterialDatePicker returns internally so roundtrips are exact all methods are static and this class is never instantiated

    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");// reuse the same utc timezone instead of recreating it on every call

    private DateUtil() {
    }

    // construction

    public static long todayUtcMillis() {   // midnight utc millis for whatever calendar day the user is in right now in their local timezone the default when opening the planner so it shows today and not some arbitrary date
        Calendar local = Calendar.getInstance();
        int year = local.get(Calendar.YEAR);
        int month = local.get(Calendar.MONTH);
        int day = local.get(Calendar.DAY_OF_MONTH);
        Calendar utc = Calendar.getInstance(UTC);
        utc.clear();
        utc.set(year, month, day, 0, 0, 0);
        return utc.getTimeInMillis();
    }

    public static long atMidnightUtc(long millis) {   // normalise any timestamp to midnight utc of the date it falls on we run every picker result through this to guarentee all stored values are aligned to midnight
        Calendar utc = Calendar.getInstance(UTC);
        utc.setTimeInMillis(millis);
        utc.set(Calendar.HOUR_OF_DAY, 0);
        utc.set(Calendar.MINUTE, 0);
        utc.set(Calendar.SECOND, 0);
        utc.set(Calendar.MILLISECOND, 0);
        return utc.getTimeInMillis();
    }

    public static long plusDays(long millis, int days) {   // add or subtract a number of days used by the prev and next day arrows in the planner
        Calendar utc = Calendar.getInstance(UTC);
        utc.setTimeInMillis(millis);
        utc.add(Calendar.DAY_OF_MONTH, days);
        return utc.getTimeInMillis();
    }

    // formatting

    public static String formatDayName(long millis) {
        return formatWithUtc(millis, "EEEE");
    }// just the day name eg "monday" its locale aware so it shows in the users language

    public static String formatLongDate(long millis) {
        return formatWithUtc(millis, "MMMM d, yyyy");
    }// long form eg "march 9, 2026" the supporting line under the day name in the planner header

    public static String formatShortDate(long millis) {
        return formatWithUtc(millis, "EEE, MMM d");
    }// compact form eg "mon, mar 9" used for toolbar titles and empty state messages

    private static String formatWithUtc(long millis, String pattern) {   // format with the given pattern always interpreting value as utc so the displayed date matches what was originally picked regardless of device timezone
        SimpleDateFormat fmt = new SimpleDateFormat(pattern, Locale.getDefault());
        fmt.setTimeZone(UTC);
        return fmt.format(new Date(millis));
    }
}
