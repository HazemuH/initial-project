package com.biomedilab.common.util;

import com.biomedilab.common.base.entity.BaseEntityInterface;
import com.biomedilab.common.constant.CommonConstant;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ListSeparator<T, R> {

    private final Function<? super T, ? extends R> transformer;

    private List<T> leftException = Collections.emptyList();
    private List<T> rightException = Collections.emptyList();
    private List<T> intersection = Collections.emptyList();

    public ListSeparator(Function<? super T, ? extends R> transformer) {
        this.transformer = transformer;
    }

    public static <T extends BaseEntityInterface> IntersectAction<T> getBaseEntityAction() {
        return (currentEntity, newEntity) -> {
            newEntity.setId(currentEntity.getId());
            BeanUtils.copyProperties(newEntity, currentEntity, CommonConstant.getDefaultIgnoreProperties());
        };
    }

    public static <T, R> List<T> getRightList(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer, IntersectAction<T> action) {
        return getSeparator(leftCollection, rightCollection, transformer, action).getRightList();
    }

    public static <T, R> List<T> getRightList(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer) {
        return getRightList(leftCollection, rightCollection, transformer, null);
    }

    public static <T, R> List<T> getLeftList(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer, IntersectAction<T> action) {
        return getSeparator(leftCollection, rightCollection, transformer, action).getLeftList();
    }

    public static <T, R> List<T> getLeftList(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer) {
        return getLeftList(leftCollection, rightCollection, transformer, null);
    }

    public static <T, R> List<T> getIntersection(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer, IntersectAction<T> action) {
        return getSeparator(leftCollection, rightCollection, transformer, action).getIntersection();
    }

    public static <T, R> List<T> getIntersection(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer) {
        return getIntersection(leftCollection, rightCollection, transformer, null);
    }

    public static <T, R> List<T> getLeftException(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer, IntersectAction<T> action) {
        return getSeparator(leftCollection, rightCollection, transformer, action).getLeftException();
    }

    public static <T, R> List<T> getLeftException(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer) {
        return getLeftException(leftCollection, rightCollection, transformer, null);
    }

    public static <T, R> List<T> getRightException(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer, IntersectAction<T> action) {
        return getSeparator(leftCollection, rightCollection, transformer, action).getRightException();
    }

    public static <T, R> List<T> getRightException(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer) {
        return getRightException(leftCollection, rightCollection, transformer, null);
    }

    private static <T, R> ListSeparator<T, R> getSeparator(List<T> leftCollection, List<T> rightCollection,
        Function<? super T, ? extends R> transformer, IntersectAction<T> action) {
        ListSeparator<T, R> separator = new ListSeparator<>(transformer);
        separator.separate(leftCollection, rightCollection, action);
        return separator;
    }

    public void separate(List<T> leftCollection, List<T> rightCollection) {
        this.separate(leftCollection, rightCollection, null);
    }

    public void separate(List<T> leftCollection, List<T> rightCollection, IntersectAction<T> action) {
        Map<R, T> leftCollectionReference = leftCollection.stream()
            .collect(Collectors.toMap(transformer, Function.identity()));
        Map<R, T> rightCollectionReference = rightCollection.stream().filter(o -> transformer.apply(o) != null)
            .collect(Collectors.toMap(transformer, Function.identity()));
        Map<Boolean, List<T>> groupedLeftCollection = leftCollection.stream().collect(Collectors
            .groupingBy(object -> rightCollectionReference.get(transformer.apply(object)) != null,
                Collectors.mapping(Function.identity(), Collectors.toList())));

        leftException =
            groupedLeftCollection.get(false) != null ? groupedLeftCollection.get(false) : Collections.emptyList();
        intersection =
            groupedLeftCollection.get(true) != null ? groupedLeftCollection.get(true) : Collections.emptyList();
        if (action != null) {
            intersection.forEach((left) -> action.apply(left, rightCollectionReference.get(transformer.apply(left))));
        }

        rightException = rightCollection.stream()
            .filter(object -> leftCollectionReference.get(transformer.apply(object)) == null)
            .collect(Collectors.toList());
    }

    public List<T> getLeftException() {
        return new ArrayList<>(leftException);
    }

    public List<T> getRightException() {
        return new ArrayList<>(rightException);
    }

    public List<T> getIntersection() {
        return new ArrayList<>(intersection);
    }

    public List<T> getLeftList() {
        List<T> right = new ArrayList<>();
        right.addAll(leftException);
        right.addAll(intersection);
        return right;
    }

    public List<T> getRightList() {
        List<T> right = new ArrayList<>();
        right.addAll(intersection);
        right.addAll(rightException);
        return right;
    }

    @FunctionalInterface
    public interface IntersectAction<T> {

        void apply(T left, T right);
    }

}