//package tj.nextshop.catalog.config;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
//import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
//import org.springframework.security.config.http.SessionCreationPolicy;
//import org.springframework.security.web.SecurityFilterChain;
//import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
//
//@Configuration
//@EnableWebSecurity
//@EnableMethodSecurity // This enables @PreAuthorize
//public class SecurityConfig {
//
//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//                .csrf(AbstractHttpConfigurer::disable)
//                .sessionManagement(session ->
//                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
//                .authorizeHttpRequests(auth -> auth
//                        // Allow public access to view products and categories
//                        .requestMatchers(HttpMethod.GET, "/api/v1/products/**").permitAll()
//                        .requestMatchers(HttpMethod.GET, "/api/v1/categories/**").permitAll()
//                        .requestMatchers(HttpMethod.GET, "/api/v1/search/**").permitAll()
//                        .requestMatchers("/actuator/**").permitAll()
//                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**").permitAll()
//                        // All other requests (POST, PUT, DELETE) require authentication
//                        // The specific roles (ADMIN vs USER) are checked by @PreAuthorize on the controller
//                        .anyRequest().authenticated()
//                );
//
//        // NOTE: Since the Gateway validates the JWT, this service usually
//        // trusts the Gateway and extracts User/Role headers.
//        // You may need to add a custom filter here to populate the SecurityContext
//        // if your Gateway passes user details via headers (e.g., X-User-Role).
//
//        return http.build();
//    }
//}
