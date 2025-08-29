package com.bmi.common.util;

import org.springframework.beans.BeanUtils;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Utility class for safe bean copying operations
 * Provides null-safe and validation-aware property copying
 */
public final class BeanCopyUtil {

    private BeanCopyUtil() {
        // Utility class - prevent instantiation
    }

    /**
     * Copy properties from source to target, excluding null values
     * 
     * @param source source object
     * @param target target object
     * @param <T> target type
     * @return target object with copied properties
     */
    public static <T> T copyPropertiesExcludeNull(Object source, T target) {
        if (source == null || target == null) {
            return target;
        }
        
        BeanUtils.copyProperties(source, target, getNullPropertyNames(source));
        return target;
    }

    /**
     * Copy properties from source to target, including only specified properties
     * 
     * @param source source object
     * @param target target object
     * @param includeProperties properties to include
     * @param <T> target type
     * @return target object with copied properties
     */
    public static <T> T copyPropertiesInclude(Object source, T target, String... includeProperties) {
        if (source == null || target == null) {
            return target;
        }
        
        Set<String> includeSet = new HashSet<>(Arrays.asList(includeProperties));
        BeanUtils.copyProperties(source, target, getExcludePropertyNames(source, includeSet));
        return target;
    }

    /**
     * Copy properties from source to target, excluding specified properties
     * 
     * @param source source object
     * @param target target object
     * @param excludeProperties properties to exclude
     * @param <T> target type
     * @return target object with copied properties
     */
    public static <T> T copyPropertiesExclude(Object source, T target, String... excludeProperties) {
        if (source == null || target == null) {
            return target;
        }
        
        Set<String> excludeSet = new HashSet<>(Arrays.asList(excludeProperties));
        BeanUtils.copyProperties(source, target, excludeSet.toArray(new String[0]));
        return target;
    }

    /**
     * Get property names that have null values
     * 
     * @param source source object
     * @return array of null property names
     */
    public static String[] getNullPropertyNames(Object source) {
        return getPropertyNamesByCondition(source, value -> value == null);
    }

    /**
     * Get property names that have non-null values
     * 
     * @param source source object
     * @return array of non-null property names
     */
    public static String[] getNonNullPropertyNames(Object source) {
        return getPropertyNamesByCondition(source, value -> value != null);
    }

    /**
     * Get property names that are empty strings
     * 
     * @param source source object
     * @return array of empty string property names
     */
    public static String[] getEmptyStringPropertyNames(Object source) {
        return getPropertyNamesByCondition(source, value -> 
            value instanceof String && ((String) value).trim().isEmpty()
        );
    }

    /**
     * Get property names that are blank (null or empty)
     * 
     * @param source source object
     * @return array of blank property names
     */
    public static String[] getBlankPropertyNames(Object source) {
        return getPropertyNamesByCondition(source, value -> 
            value == null || (value instanceof String && ((String) value).trim().isEmpty())
        );
    }

    /**
     * Get property names by custom condition
     * 
     * @param source source object
     * @param condition condition to check
     * @return array of property names matching the condition
     */
    public static String[] getPropertyNamesByCondition(Object source, PropertyCondition condition) {
        if (source == null) {
            return new String[0];
        }

        return Arrays.stream(BeanUtils.getPropertyDescriptors(source.getClass()))
            .filter(pd -> pd.getReadMethod() != null)
            .filter(pd -> {
                try {
                    Object value = pd.getReadMethod().invoke(source);
                    return condition.test(value);
                } catch (Exception e) {
                    return false;
                }
            })
            .map(pd -> pd.getName())
            .toArray(String[]::new);
    }

    /**
     * Get exclude property names for properties not in include set
     * 
     * @param source source object
     * @param includeProperties properties to include
     * @return array of properties to exclude
     */
    private static String[] getExcludePropertyNames(Object source, Set<String> includeProperties) {
        return Arrays.stream(BeanUtils.getPropertyDescriptors(source.getClass()))
            .map(pd -> pd.getName())
            .filter(name -> !includeProperties.contains(name))
            .toArray(String[]::new);
    }

    /**
     * Functional interface for property condition checking
     */
    @FunctionalInterface
    public interface PropertyCondition {
        boolean test(Object value);
    }
} 