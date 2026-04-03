package com.wingbank.smeportal.config;

import com.wingbank.smeportal.model.enums.ServiceStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.util.Arrays;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PostgresSchemaSync {

    private final JdbcTemplate jdbcTemplate;
    private final DataSource dataSource;

    @EventListener(ApplicationReadyEvent.class)
    public void syncCustomerServiceStatusConstraint() {
        if (!isPostgres()) {
            return;
        }

        String allowedStatuses = Arrays.stream(ServiceStatus.values())
                .map(status -> "'" + status.name() + "'")
                .collect(Collectors.joining(", "));

        jdbcTemplate.execute("ALTER TABLE customer_service_requests DROP CONSTRAINT IF EXISTS customer_service_requests_status_check");
        jdbcTemplate.execute("""
                ALTER TABLE customer_service_requests
                ADD CONSTRAINT customer_service_requests_status_check
                CHECK (status IN (%s))
                """.formatted(allowedStatuses));
    }

    private boolean isPostgres() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.getMetaData().getDatabaseProductName().toLowerCase().contains("postgresql");
        } catch (Exception ignored) {
            return false;
        }
    }
}
