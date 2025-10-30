package com.biomedilab.common.specification.factory;

import com.biomedilab.common.specification.executor.OperationExecutorWrapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.factory.config.AbstractFactoryBean;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

@Data
@EqualsAndHashCode(callSuper = false)
public class QuerySpecificationBuilderFactoryBean extends AbstractFactoryBean<Object> {

    private Class<?> type;

    private OperationExecutorWrapper operationExecutorWrapper;

    @Override
    public Class<?> getObjectType() {
        return this.type;
    }

    @Override
    protected Object createInstance() throws Exception {
        QuerySpecificationBuilderProxyTarget target = new QuerySpecificationBuilderProxyTarget(
            operationExecutorWrapper);
        return Proxy
            .newProxyInstance(this.type.getClassLoader(), new Class<?>[] { this.type }, new InvocationHandler() {

                @Override
                public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {

                    if ("equals".equals(method.getName())) {
                        try {
                            Object otherHandler =
                                args.length > 0 && args[0] != null ? Proxy.getInvocationHandler(args[0]) : null;
                            return equals(otherHandler);
                        } catch (IllegalArgumentException e) {
                            return false;
                        }
                    } else if ("hashCode".equals(method.getName())) {
                        return hashCode();
                    } else if ("toString".equals(method.getName())) {
                        return toString();
                    } else {
                        return target.invoke(proxy, method, args);
                    }
                }
            });
    }

    @Override
    public boolean isSingleton() {
        return true;
    }
}
