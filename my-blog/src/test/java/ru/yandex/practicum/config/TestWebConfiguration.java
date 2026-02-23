package ru.yandex.practicum.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("test")
@Import({
        WebConfiguration.class,
        TestDataSourceConfiguration.class
})
public class TestWebConfiguration {
}