package com.Project.ProjectC.config;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/** Removes the old one-invoice-per-booking constraint from existing databases. */
@Component
@RequiredArgsConstructor
public class InvoiceSchemaMigration implements ApplicationRunner {
    private final JdbcTemplate jdbc;

    @Override
    public void run(ApplicationArguments args) {
        List<String> constraints = jdbc.queryForList("""
                select c.conname from pg_constraint c
                join pg_attribute a on a.attrelid = c.conrelid
                    and a.attnum = c.conkey[1]
                where c.conrelid = 'public.invoices'::regclass
                    and c.contype = 'u' and array_length(c.conkey, 1) = 1
                    and a.attname = 'booking_id'
                """, String.class);
        for (String name : constraints) {
            jdbc.execute("alter table public.invoices drop constraint \"" + name.replace("\"", "\"\"") + "\"");
        }
        jdbc.execute("create index if not exists invoices_booking_id_idx on public.invoices (booking_id)");
    }
}
