package tj.nextshop.inventory.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableJpaRepositories(basePackages = "tj.nextshop.inventory.adapter.out.persistence")
//@EnableJpaAuditing
@EnableTransactionManagement
public class DatabaseConfig {
}