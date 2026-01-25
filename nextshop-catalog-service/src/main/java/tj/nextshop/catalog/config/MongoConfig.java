package tj.nextshop.catalog.config;


import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
@EnableMongoRepositories(basePackages = "tj.nextshop.catalog.adapter.out.persistence")
//@EnableMongoAuditing
public class MongoConfig {
}