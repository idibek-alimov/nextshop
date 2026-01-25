package tj.nextshop.user.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan(basePackages = "tj.nextshop.user.adapter.out.persistence")
public class MapperConfig {
}
