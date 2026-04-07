package ru.yandex.practicum;

import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import ru.yandex.practicum.config.TestWebConfiguration;

class MyBlogAppTest {
    public static void main(String[] args) {
        AnnotationConfigWebApplicationContext context = new AnnotationConfigWebApplicationContext();
        context.getEnvironment().setActiveProfiles("test");

        context.register(TestWebConfiguration.class);
        context.setServletContext(new MockServletContext());

        context.refresh();

        System.out.println("Test application context started successfully.");

        context.close();
    }
}