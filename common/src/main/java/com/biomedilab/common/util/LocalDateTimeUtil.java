package com.biomedilab.common.util;

import org.springframework.util.Assert;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalUnit;
import java.util.Locale;
import java.util.Optional;

public abstract class LocalDateTimeUtil {

    private static final LocalTime BEFORE_MIDNIGHT = LocalTime.of(23, 59, 59, 999_999_999);

    public static LocalDateTime parse(CharSequence text, DateTimeFormatter formatter) {
        Assert.notNull(formatter, "formatter cannot be null");
        return Optional.ofNullable(text).map(s -> LocalDateTime.parse(s, formatter)).orElse(null);
    }

    public static LocalDateTime parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public static LocalDateTime parse(CharSequence text, String pattern, Locale locale) {
        return parse(text, DateTimeFormatter.ofPattern(pattern, locale));
    }

    public static LocalDateTime parse(CharSequence text, String pattern) {
        return parse(text, pattern, Locale.US);
    }

    public static LocalDateTime parse(Long timestamp, ZoneId zoneId) {
        Assert.notNull(zoneId, "zoneId cannot be null");
        return Optional.ofNullable(timestamp).map(Instant::ofEpochMilli)
            .map(i -> i.atZone(zoneId)).map(ZonedDateTime::toLocalDateTime).orElse(null);
    }

    public static LocalDateTime parse(Long timestamp) {
        return parse(timestamp, ZoneOffset.UTC);
    }

    public static String toString(LocalDateTime date, DateTimeFormatter formatter) {
        return Optional.ofNullable(date).map(d -> d.format(formatter)).orElse(null);
    }

    public static String toString(LocalDateTime date, String pattern, Locale locale) {
        return toString(date, DateTimeFormatter.ofPattern(pattern, locale));
    }

    public static String toString(LocalDateTime date, String pattern) {
        return toString(date, pattern, Locale.US);
    }
    public static String toString(LocalDateTime date) {
        return toString(date, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public static LocalDateTime build(int year, int month, int day, int hour, int minute, int second) {
        return LocalDate.of(year, month, day).atTime(hour, minute, second);
    }

    public static LocalDateTime build(LocalDate date) {
        return date.atStartOfDay();
    }

    public static LocalDateTime build(int year, int month, int day) {
        return LocalDate.of(year, month, day).atStartOfDay();
    }

    public static LocalDateTime firstDateOf(int year, int month) {
        return build(year, month, 1);
    }

    public static LocalDateTime firstDateOf(int year) {
        return firstDateOf(year, 1);
    }

    public static LocalDateTime lastDateOf(int year, int month) {
        return firstDateOf(year, month).plusMonths(1).minusDays(1);
    }

    public static LocalDateTime lastDateOf(int year) {
        return firstDateOf(year + 1).minusDays(1);
    }

    public static LocalDateTime lastSecondOf(LocalDate date) {
        return date.atTime(BEFORE_MIDNIGHT);
    }

    public static LocalDateTime lastSecondOf(int year, int month, int day) {
        return LocalDate.of(year, month, day).atTime(BEFORE_MIDNIGHT);
    }

    public static LocalDateTime lastSecondOf(int year, int month) {
        return firstDateOf(year, month).plusMonths(1).minusNanos(1);
    }

    public static LocalDateTime lastSecondOf(int year) {
        return firstDateOf(year + 1).minusNanos(1);
    }

    /**
     * <p>
     * The calculation returns a whole number, representing the number of
     * complete units between the two date-times.
     * For example, the amount in months between 2012-06-15T00:00 and 2012-08-14T23:59
     * will only be one month as it is one minute short of two months.
     * <p>
     * There are two equivalent ways of using this method.
     * The first is to invoke this method.
     * The second is to use {@link TemporalUnit#between(Temporal, Temporal)}:
     * <pre>
     *   // these two lines are equivalent
     *   amount = start.until(end, MONTHS);
     *   amount = MONTHS.between(start, end);
     * </pre>
     * The choice should be made based on which makes the code more readable.
     * <p>
     * Please see {@link LocalDateTime#until(Temporal, TemporalUnit)} to see the complete documentation
     * @param lowerBoundary
     * @param upperBoundary
     * @param unit
     * @return
     */
    public static long difference(LocalDateTime lowerBoundary, LocalDateTime upperBoundary, ChronoUnit unit) {
        Assert.notNull(lowerBoundary, "lowerBoundary cannot be null");
        Assert.notNull(upperBoundary, "upperBoundary cannot be null");
        Assert.notNull(unit, "unit cannot be null");
        return unit.between(lowerBoundary, upperBoundary);
    }

}
