package com.biomedilab.common.util;

import org.springframework.util.Assert;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalUnit;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public abstract class LocalDateUtil {

    public static LocalDate parse(CharSequence text, DateTimeFormatter formatter) {
        Assert.notNull(formatter, "formatter cannot be null");
        return Optional.ofNullable(text).map(s -> LocalDate.parse(s, formatter)).orElse(null);
    }

    public static LocalDate parse(CharSequence text) {
        return parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public static LocalDate parse(CharSequence text, String pattern, Locale locale) {
        return parse(text, DateTimeFormatter.ofPattern(pattern, locale));
    }

    public static LocalDate parse(CharSequence text, String pattern) {
        return parse(text, pattern, Locale.US);
    }

    public static LocalDate parse(Long timestamp) {
        return parse(timestamp, ZoneOffset.UTC);
    }

    public static LocalDate parse(Long timestamp, ZoneId zoneId) {
        Assert.notNull(zoneId, "zoneId cannot be null");
        return Optional.ofNullable(timestamp).map(Instant::ofEpochMilli)
            .map(i -> i.atZone(zoneId)).map(ZonedDateTime::toLocalDate).orElse(null);
    }

    public static String toString(LocalDate date, DateTimeFormatter formatter) {
        return Optional.ofNullable(date).map(d -> d.format(formatter)).orElse(null);
    }

    public static String toString(LocalDate date, String pattern, Locale locale) {
        return toString(date, DateTimeFormatter.ofPattern(pattern, locale));
    }

    public static String toString(LocalDate date, String pattern) {
        return toString(date, pattern, Locale.US);
    }
    public static String toString(LocalDate date) {
        return toString(date, DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public static LocalDate build(int year, int month, int day) {
        return LocalDate.of(year, month, day);
    }

    public static LocalDate firstDateOf(int year, int month) {
        return build(year, month, 1);
    }

    public static LocalDate firstDateOf(int year) {
        return firstDateOf(year, 1);
    }

    public static LocalDate lastDateOf(int year, int month) {
        return firstDateOf(year, month).plusMonths(1).minusDays(1);
    }

    public static LocalDate lastDateOf(int year) {
        return firstDateOf(year + 1).minusDays(1);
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
     * Please see {@link LocalDate#until(Temporal, TemporalUnit)} to see the complete documentation
     * @param lowerBoundary
     * @param upperBoundary
     * @param unit
     * @return difference based on {@link ChronoUnit}
     */
    public static long difference(LocalDate lowerBoundary, LocalDate upperBoundary, ChronoUnit unit) {
        Assert.notNull(lowerBoundary, "lowerBoundary cannot be null");
        Assert.notNull(upperBoundary, "upperBoundary cannot be null");
        Assert.notNull(unit, "unit cannot be null");
        return unit.between(lowerBoundary, upperBoundary);
    }

    static Stream<LocalDate> getDatesStream(LocalDate date, long day, boolean isForward) {
        Assert.notNull(date, "date cannot be null");
        long absoluteDays = Math.abs(day);
        UnaryOperator<LocalDate> op = isForward ? d -> d.plusDays(1) : d -> date.minusDays(1);
        return Stream.iterate(date, op).limit(absoluteDays + 1);
    }

    public static List<LocalDate> getDates(LocalDate date, long day, boolean isForward) {
        return getDatesStream(date, day, isForward).collect(Collectors.toList());
    }

    public static List<LocalDate> getDates(LocalDate lowerBoundary, LocalDate upperBoundary) {
        long day = ChronoUnit.DAYS.between(lowerBoundary, upperBoundary);
        boolean isForward = day > 0;
        return getDates(lowerBoundary, day, isForward);
    }

}
