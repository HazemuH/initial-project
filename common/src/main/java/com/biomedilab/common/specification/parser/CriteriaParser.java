package com.biomedilab.common.specification.parser;

import com.biomedilab.common.specification.criteria.Criteria;
import com.biomedilab.common.specification.criteria.Criterion;
import com.biomedilab.common.specification.criteria.SingleCriterion;
import com.biomedilab.common.specification.exception.InvalidCharacterCriteria;
import com.biomedilab.common.specification.exception.InvalidCriteriaFormat;
import com.biomedilab.common.specification.operation.LogicalOperand;
import com.biomedilab.common.specification.operation.SearchOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.util.EmptyStackException;
import java.util.Optional;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
public abstract class CriteriaParser {

    private static final Pattern CRITERIA_PATTERN = Pattern.compile("([\\w\\.]+?)(:|<|>)([^,|><()]*)");

    private static final char AND = LogicalOperand.AND.getValue().charAt(0);
    private static final char OR = LogicalOperand.OR.getValue().charAt(0);
    private static final char OPEN_PARENTHESES = '(';
    private static final char CLOSE_PARENTHESES = ')';
    private static final String ENCODING = "UTF-8";

    private static final int KEY = 1;
    private static final int OPERAND = 2;
    private static final int VALUE = 3;

    /**
     * Parse to new {@link Criteria} for the given {@link String}.
     *
     * @param query may be {@literal null}
     * <p>
     *  Valid format :
     *     <ul>
     *      <li>{@literal keyA:valueA,keyB:valueB}</li>
     *      <li>{@literal keyA:valueA|keyB:valueB}</li>
     *      <li>{@literal (keyA:valueA)}</li>
     *      <li>{@literal (keyA:valueA,keyB:valueB)}</li>
     *      <li>{@literal (keyA:valueA|keyB:valueB)}</li>
     *      <li>{@literal (keyA:valueA,keyB:valueB|keyC:valueC)} with precedence AND</li>
     *      <li>{@literal (keyA:valueA,(keyB:valueB|keyC:valueC))} with precedence OR</li>
     *    </ul>
     *  Invalid format:
     *     <ul>
     *      <li>{@literal ,keyA:valueA}</li>
     *      <li>{@literal keyA:valueA,}</li>
     *      <li>{@literal |keyA:valueA}</li>
     *      <li>{@literal keyA:valueA|}</li>
     *      <li>{@literal (,keyA:valueA,keyB:valueB)}</li>
     *      <li>{@literal (keyA:valueA,keyB:valueB,)}</li>
     *     </ul>
     * </p>
     * @throws InvalidCharacterCriteria if unrecognized character was found
     * @throws InvalidCriteriaFormat if format not match
     * @return {@link Criteria} cannot be null
     * If value of query passed by is null or empty, it will return {@link Criterion#EMPTY} wrapped by {@link Criteria}
     */
    public static Criteria parse(String query) {
        try {
            if (!StringUtils.hasText(query)) {
                return Criteria.where(Criterion.EMPTY);
            }
            Stack<Criteria> values = new Stack<>();
            Stack<Character> operations = new Stack<>();
            Matcher matcher = CRITERIA_PATTERN.matcher(query);
            int index = 0;
            int queryLength = query.length();
            while (index < queryLength) {
                char character = query.charAt(index);
                if (character == OPEN_PARENTHESES) {
                    operations.push(query.charAt(index++));
                } else if (character == CLOSE_PARENTHESES) {
                    while (operations.peek() != OPEN_PARENTHESES) {
                        values.push(operate(operations.pop(), values.pop(), values.pop()));
                    }
                    operations.pop();
                    index++;
                } else if (character == AND || character == OR) {
                    while (!operations.empty() && hasPrecedence(character, operations.peek())) {
                        values.push(operate(operations.pop(), values.pop(), values.pop()));
                    }
                    operations.push(query.charAt(index++));
                } else if (matcher.find() && matcher.start() == index) {
                    values.push(buildCriterion(matcher));
                    index = index + matcher.end() - matcher.start();
                } else {
                    throw new InvalidCharacterCriteria();
                }
            }
            while (!operations.empty()) {
                values.push(operate(operations.pop(), values.pop(), values.pop()));
            }
            return values.pop();
        } catch (EmptyStackException ex) {
            throw new InvalidCriteriaFormat();
        }
    }

    private static Criteria buildCriterion(Matcher matcher) {
        String key = matcher.group(KEY);
        SearchOperation operation = SearchOperation.getOperation(matcher.group(OPERAND));
        Object value = Optional.ofNullable(matcher.group(VALUE)).map(Object::toString).map(o -> {
            try {
                return URLDecoder.decode(o, ENCODING);
            } catch (UnsupportedEncodingException e) {
                log.info("Unsupported encoding 'UTF-8' encoding while decode query criteria");
                return "";
            }
        }).orElse("");
        return Criteria.where(SingleCriterion.build(key, operation, value));
    }

    private static Criteria operate(Character operator, Criteria rhs, Criteria lhs) {
        return operator == AND ? lhs.and(rhs) : lhs.or(rhs);
    }

    private static boolean hasPrecedence(char op1, char op2) {
        return !(op2 == OPEN_PARENTHESES || op2 == CLOSE_PARENTHESES) && !(op1 == AND && op2 == OR);
    }
}
