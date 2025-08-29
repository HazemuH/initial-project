package com.bmi.common.helper;

import com.bmi.common.util.PreconditionUtil;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

public class ContextLookUpHelper implements ApplicationContextAware {

    private static ApplicationContext staticApplicationContext;

    public static Object getBean(String beanName) {
        PreconditionUtil.assertNotNull(staticApplicationContext, "application context is null");
        return staticApplicationContext.getBean(beanName);
    }

    private static void setStaticApplicationContext(ApplicationContext applicationContext) {
        staticApplicationContext = applicationContext;
    }

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        setStaticApplicationContext(applicationContext);
    }
}
