package com.sharemoney.common.config;

import com.zaxxer.hikari.HikariDataSource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.autoconfigure.health.HealthContributorAutoConfiguration;
import org.springframework.boot.actuate.autoconfigure.jdbc.DataSourceHealthContributorAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class ApplicationConfigTest {

    private final ApplicationContextRunner contextRunner = new ApplicationContextRunner()
            .withInitializer(new ConfigDataApplicationContextInitializer())
            .withConfiguration(AutoConfigurations.of(
                    DataSourceAutoConfiguration.class,
                    HealthContributorAutoConfiguration.class,
                    DataSourceHealthContributorAutoConfiguration.class));

    @Test
    void healthEndpointDoesNotCheckDatabase() {
        contextRunner.run(context -> assertThat(context)
                .hasNotFailed()
                .doesNotHaveBean("dbHealthContributor"));
    }

    @Test
    void connectionPoolReleasesAllIdleConnections() {
        contextRunner.run(context -> {
            HikariDataSource dataSource = context.getBean(HikariDataSource.class);
            assertThat(dataSource.getMinimumIdle()).isZero();
            assertThat(dataSource.getIdleTimeout()).isEqualTo(60_000);
        });
    }

    @Test
    void environmentVariablesOverrideDefaults() {
        contextRunner
                .withPropertyValues("HEALTH_DB_ENABLED=true", "DB_MIN_IDLE=3", "DB_IDLE_TIMEOUT=120000")
                .run(context -> {
                    assertThat(context).hasBean("dbHealthContributor");
                    HikariDataSource dataSource = context.getBean(HikariDataSource.class);
                    assertThat(dataSource.getMinimumIdle()).isEqualTo(3);
                    assertThat(dataSource.getIdleTimeout()).isEqualTo(120_000);
                });
    }
}
