package com.biomedilab.common.util;

import org.springframework.util.Assert;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;

public abstract class TimestampUtil {

    public static Long parse(OffsetDateTime datetime) {
        return Optional.ofNullable(datetime).map(Instant::from).map(Instant::toEpochMilli).orElse(null);
    }

    public static Long parse(ZonedDateTime datetime) {
        return Optional.ofNullable(datetime).map(Instant::from).map(Instant::toEpochMilli).orElse(null);
    }

    public static Long parse(LocalDateTime datetime, ZoneId zoneId) {
        Assert.notNull(zoneId, "zoneId cannot be null");
        return parse(Optional.ofNullable(datetime).map(d -> d.atZone(zoneId)).orElse(null));
    }

    public static Long parse(LocalDateTime datetime) {
        return parse(Optional.ofNullable(datetime).map(d -> d.atZone(ZoneOffset.UTC)).orElse(null));
    }

    public static Long parse(LocalDate date, ZoneId zoneId) {
        return parse(Optional.ofNullable(date).map(LocalDate::atStartOfDay).orElse(null), zoneId);
    }

    public static Long parse(LocalDate date) {
        return parse(Optional.ofNullable(date).map(LocalDate::atStartOfDay).orElse(null));
    }

    public static String toString(Long timestamp, DateTimeFormatter formatter, ZoneId zoneId) {
        Assert.notNull(formatter, "formatter cannot be null");
        Assert.notNull(zoneId, "zoneId cannot be null");
        return Optional.ofNullable(timestamp)
            .map(Instant::ofEpochMilli)
            .map(i -> i.atZone(zoneId))
            .map(formatter::format)
            .orElse(null);
    }

    public static String toString(Long timestamp, DateTimeFormatter formatter) {
        return toString(timestamp, formatter, ZoneOffset.UTC);
    }

    public static String toString(Long timestamp, String pattern, Locale locale, ZoneId zoneId) {
        return toString(timestamp, DateTimeFormatter.ofPattern(pattern, locale), zoneId);
    }

    public static String toString(Long timestamp, String pattern, Locale locale) {
        return toString(timestamp, DateTimeFormatter.ofPattern(pattern, locale));
    }

    public static String toString(Long timestamp, String pattern) {
        return toString(timestamp, pattern, Locale.US);
    }

    public static String toString(Long timestamp) {
        return toString(timestamp, DateTimeFormatter.ISO_ZONED_DATE_TIME);
    }

    public static Long build(int year, int month, int day, int hour, int minute, int second, ZoneId zoneId) {
        Assert.notNull(zoneId, "zoneId cannot be null");
        return LocalDateTime.of(year, month, day, hour, minute, second).atZone(zoneId).toInstant().toEpochMilli();
    }

    public static Long build(int year, int month, int day, ZoneId zoneId) {
        return build(year, month, day, 0, 0, 0, zoneId);
    }

    public static Long build(int year, int month, int day, int hour, int minute, int second) {
        return build(year, month, day, hour, minute, second, ZoneOffset.UTC);
    }

    public static Long build(int year, int month, int day) {
        return build(year, month, day, 0, 0, 0);
    }

    public static Long firstDateOf(int year, int month, ZoneId zoneId) {
        Assert.notNull(zoneId, "zoneId cannot be null");
        return LocalDateUtil.firstDateOf(year, month).atStartOfDay().atZone(zoneId).toInstant().toEpochMilli();
    }

    public static Long firstDateOf(int year, int month) {
        return firstDateOf(year, month, ZoneOffset.UTC);
    }

    public static Long firstDateOf(int year, ZoneId zoneId) {
        return firstDateOf(year, 1, zoneId);
    }

    public static Long firstDateOf(int year) {
        return firstDateOf(year, 1);
    }

    public static Long lastDateOf(int year, int month, ZoneId zoneId) {
        Assert.notNull(zoneId, "zoneId cannot be null");
        return LocalDateUtil.lastDateOf(year, month).atStartOfDay().atZone(zoneId).toInstant().toEpochMilli();
    }

    public static Long lastDateOf(int year, int month) {
        return lastDateOf(year, month, ZoneOffset.UTC);
    }

    public static Long lastDateOf(int year, ZoneId zoneId) {
        return lastDateOf(year, 12, zoneId);
    }

    public static Long lastDateOf(int year) {
        return lastDateOf(year, ZoneOffset.UTC);
    }

    public static Long lastSecondOf(LocalDate date, ZoneId zoneId) {
        Assert.notNull(zoneId, "zoneId cannot be null");
        return LocalDateTimeUtil.lastSecondOf(date).atZone(zoneId).toInstant().toEpochMilli();
    }

    public static Long lastSecondOf(LocalDate date) {
        return LocalDateTimeUtil.lastSecondOf(date).atZone(ZoneOffset.UTC).toInstant().toEpochMilli();
    }

    public static Long lastSecondOf(int year, int month, int day, ZoneId zoneId) {
        Assert.notNull(zoneId, "zoneId cannot be null");
        return LocalDateTimeUtil.lastSecondOf(year, month, day).atZone(zoneId).toInstant().toEpochMilli();
    }

    public static Long lastSecondOf(int year, int month, int day) {
        return lastSecondOf(year, month, day, ZoneOffset.UTC);
    }

    public static Long lastSecondOf(int year, int month, ZoneId zoneId) {
        Assert.notNull(zoneId, "zoneId cannot be null");
        return LocalDateTimeUtil.lastSecondOf(year, month).atZone(zoneId).toInstant().toEpochMilli();
    }

    public static Long lastSecondOf(int year, int month) {
        return lastSecondOf(year, month, ZoneOffset.UTC);
    }

    public static Long lastSecondOf(int year, ZoneId zoneId) {
        return lastSecondOf(year, 12, zoneId);
    }

    public static Long lastSecondOf(int year) {
        return lastSecondOf(year, ZoneOffset.UTC);
    }

    public static long difference(Long lowerBoundary, Long upperBoundary, ChronoUnit unit, ZoneId zoneId) {
        Assert.notNull(lowerBoundary, "lowerBoundary cannot be null");
        Assert.notNull(upperBoundary, "upperBoundary cannot be null");
        Assert.notNull(unit, "unit cannot be null");
        Assert.notNull(zoneId, "zoneId cannot be null");
        return unit.between(Instant.ofEpochMilli(lowerBoundary).atZone(zoneId),
            Instant.ofEpochMilli(upperBoundary).atZone(zoneId));
    }

    public static long difference(Long lowerBoundary, Long upperBoundary, ChronoUnit unit) {
        return difference(lowerBoundary, upperBoundary, unit, ZoneOffset.UTC);
    }

    public static List<Long> getDates(Long date, long day, boolean isForward, ZoneId zoneId) {
        Assert.notNull(zoneId, "zoneId cannot be null");
        LocalDate localDate = Instant.ofEpochMilli(date).atZone(zoneId).toLocalDate();
        return LocalDateUtil.getDatesStream(localDate, day, isForward)
            .map(d -> d.atStartOfDay(zoneId))
            .map(Instant::from)
            .map(Instant::toEpochMilli)
            .collect(Collectors.toList());
    }

    public static List<Long> getDates(Long date, long day, boolean isForward) {
        return getDates(date, day, isForward, ZoneOffset.UTC);
    }

    public static List<Long> getDates(Long lowerBoundary, Long upperBoundary, ZoneId zoneId) {
        long day = ChronoUnit.DAYS.between(Instant.ofEpochMilli(lowerBoundary), Instant.ofEpochMilli(upperBoundary));
        boolean isForward = day > 0;
        return getDates(lowerBoundary, day, isForward, zoneId);
    }

    public static List<Long> getDates(Long lowerBoundary, Long upperBoundary) {
        return getDates(lowerBoundary, upperBoundary, ZoneOffset.UTC);
    }
}
