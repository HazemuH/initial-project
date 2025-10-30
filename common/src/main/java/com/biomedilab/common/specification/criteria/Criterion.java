package com.biomedilab.common.specification.criteria;

import com.biomedilab.common.specification.builder.EntitySpecificationBuilder;
import org.springframework.data.jpa.domain.Specification;

public interface Criterion {

    Criterion EMPTY = new Criterion() {
        @Override
        public <T> Specification<T> toSpecification(EntitySpecificationBuilder<T> specificationBuilder) {
            return null;
        }

        @Override
        public String toString() {
            return "";
        }

        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public int hashCode() {
            return toString().hashCode();
        }

        @Override
        public boolean equals(Object obj) {
            return (obj instanceof Criterion) && this.toString().equals(obj.toString());
        }
    };

    /**
     * A method to parse {@link Criterion} to specification
     *
     * @param specificationBuilder of entity
     * @return {@link Specification}
     */
    <T> Specification<T> toSpecification(EntitySpecificationBuilder<T> specificationBuilder);

    default boolean isEmpty() {
        return false;
    }
}
