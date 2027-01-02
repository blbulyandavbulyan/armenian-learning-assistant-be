package com.blbulyandavbulyan.larm.exercise;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A wrong setting stops the application from starting, so it can't be tested through the API.
 */
class ExercisePropertiesTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(ValidationAutoConfiguration.class))
            .withUserConfiguration(PropertiesConfiguration.class);

    @Test
    void oneAttemptIsAllowed() {
        contextRunner.withPropertyValues("app.exercise.max-attempts-per-sub-item=1")
                .run(context -> assertThat(context.getBean(ExerciseProperties.class)).isEqualTo(new ExerciseProperties(1)));
    }

    @Test
    void zeroAttemptsStopTheStartup() {
        contextRunner.withPropertyValues("app.exercise.max-attempts-per-sub-item=0")
                .run(context -> assertThat(context).getFailure().rootCause()
                        .hasMessageContaining("maxAttemptsPerSubItem")
                        .hasMessageContaining("must be greater than or equal to 1"));
    }

    @EnableConfigurationProperties(ExerciseProperties.class)
    static class PropertiesConfiguration {
    }
}
