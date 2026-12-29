package com.borrowbox.app.utils;

import android.content.Context;

import com.borrowbox.app.R;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;

public final class DateUtils {

    private DateUtils() {
    }

    /** A date in the phone's own language and order, such as "3 Jan 2027". */
    public static String format(LocalDate date) {
        return date.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM));
    }

    /** Negative once the date has passed. */
    public static int daysUntil(LocalDate date) {
        return (int) ChronoUnit.DAYS.between(LocalDate.now(), date);
    }

    public static String remaining(Context context, LocalDate returnDate) {
        int days = daysUntil(returnDate);
        if (days == 0) {
            return context.getString(R.string.due_today);
        }
        return days > 0
                ? context.getResources().getQuantityString(R.plurals.days_left, days, days)
                : context.getResources().getQuantityString(R.plurals.days_overdue, -days, -days);
    }

    /** The Material date picker works in UTC milliseconds. */
    public static long toPickerMillis(LocalDate date) {
        return date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli();
    }

    public static LocalDate fromPickerMillis(long millis) {
        return Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate();
    }
}
