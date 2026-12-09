package org.example.config;

import org.jspecify.annotations.NonNull;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringContext implements ApplicationContextAware {

    private static volatile ApplicationContext context;

    public static <T> T getBean(Class<T> beanClass) {
        ApplicationContext currentContext = context;
        if (null == currentContext) {
            throw new IllegalStateException(
                    "ApplicationContext has not been initialized yet. "
                            + "Ensure SpringContext is registered as a Spring bean and the context has started.");
        }
        return currentContext.getBean(beanClass);
    }

    public static boolean containsBean(String name) {
        return context.containsBean(name);
    }

    @Override
    public void setApplicationContext(@NonNull ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }
}
