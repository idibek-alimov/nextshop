# NextShop E-Commerce Platform - Complete Multi-Module Maven Structure

## 📁 Project Directory Layout

```
nextshop/
├── nextshop-parent/
│   └── pom.xml
├── nextshop-common/
│   ├── pom.xml
│   └── src/
│       └── main/
│           └── java/
│               └── com/nextshop/common/
│                   ├── constants/
│                   │   ├── ErrorCodes.java
│                   │   ├── KafkaTopics.java
│                   │   └── ServiceNames.java
│                   ├── dto/
│                   │   ├── ErrorResponse.java
│                   │   ├── PageResponse.java
│                   │   └── ValidationError.java
│                   ├── exception/
│                   │   ├── BusinessException.java
│                   │   ├── ResourceNotFoundException.java
│                   │   ├── DuplicateResourceException.java
│                   │   ├── InvalidRequestException.java
│                   │   └── ServiceUnavailableException.java
│                   ├── handler/
│                   │   └── GlobalExceptionHandler.java
│                   └── util/
│                       ├── DateTimeUtil.java
│                       └── JsonUtil.java
├── nextshop-config/
│   ├── pom.xml
│   ├── src/
│   │   └── main/
│   │       └── resources/
│   │           ├── bootstrap.yml
│   │           └── application.yml
│   └── README.md
├── nextshop-discovery/
│   ├── pom.xml
│   ├── Dockerfile
│   └── src/
│       └── main/
│           ├── java/
│           │   └── com/nextshop/discovery/
│           │       └── DiscoveryServerApplication.java
│           └── resources/
│               └── application.yml
├── docker-compose.yml
└── README.md
```

---

## 📄 nextshop-parent/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.nextshop</groupId>
    <artifactId>nextshop-parent</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>

    <name>NextShop Parent</name>
    <description>Parent POM for NextShop E-Commerce Platform</description>

    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>3.2.0</version>
        <relativePath/>
    </parent>

    <properties>
        <!-- Java Version -->
        <java.version>17</java.version>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>

        <!-- Spring Cloud -->
        <spring-cloud.version>2023.0.0</spring-cloud.version>

        <!-- Database Drivers -->
        <postgresql.version>42.7.1</postgresql.version>
        <mongodb.version>4.11.1</mongodb.version>

        <!-- Kafka -->
        <kafka.version>3.6.1</kafka.version>
        <spring-kafka.version>3.1.0</spring-kafka.version>

        <!-- Redis -->
        <jedis.version>5.1.0</jedis.version>

        <!-- Resilience4j -->
        <resilience4j.version>2.1.0</resilience4j.version>

        <!-- Utilities -->
        <lombok.version>1.18.30</lombok.version>
        <mapstruct.version>1.5.5.Final</mapstruct.version>

        <!-- OpenAPI / Swagger -->
        <springdoc-openapi.version>2.3.0</springdoc-openapi.version>

        <!-- JWT -->
        <jjwt.version>0.12.3</jjwt.version>

        <!-- Validation -->
        <jakarta-validation.version>3.0.2</jakarta-validation.version>

        <!-- Testing -->
        <testcontainers.version>1.19.3</testcontainers.version>
        <rest-assured.version>5.4.0</rest-assured.version>

        <!-- Build Plugins -->
        <maven-compiler-plugin.version>3.11.0</maven-compiler-plugin.version>
        <maven-surefire-plugin.version>3.2.2</maven-surefire-plugin.version>
    </properties>

    <modules>
        <module>nextshop-common</module>
        <module>nextshop-config</module>
        <module>nextshop-discovery</module>
    </modules>

    <dependencyManagement>
        <dependencies>
            <!-- Spring Cloud BOM -->
            <dependency>
                <groupId>org.springframework.cloud</groupId>
                <artifactId>spring-cloud-dependencies</artifactId>
                <version>${spring-cloud.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>

            <!-- Internal Modules -->
            <dependency>
                <groupId>com.nextshop</groupId>
                <artifactId>nextshop-common</artifactId>
                <version>${project.version}</version>
            </dependency>

            <!-- PostgreSQL -->
            <dependency>
                <groupId>org.postgresql</groupId>
                <artifactId>postgresql</artifactId>
                <version>${postgresql.version}</version>
            </dependency>

            <!-- MongoDB -->
            <dependency>
                <groupId>org.mongodb</groupId>
                <artifactId>mongodb-driver-sync</artifactId>
                <version>${mongodb.version}</version>
            </dependency>

            <!-- Redis / Jedis -->
            <dependency>
                <groupId>redis.clients</groupId>
                <artifactId>jedis</artifactId>
                <version>${jedis.version}</version>
            </dependency>

            <!-- Kafka -->
            <dependency>
                <groupId>org.apache.kafka</groupId>
                <artifactId>kafka-clients</artifactId>
                <version>${kafka.version}</version>
            </dependency>

            <dependency>
                <groupId>org.springframework.kafka</groupId>
                <artifactId>spring-kafka</artifactId>
                <version>${spring-kafka.version}</version>
            </dependency>

            <dependency>
                <groupId>org.apache.kafka</groupId>
                <artifactId>kafka-streams</artifactId>
                <version>${kafka.version}</version>
            </dependency>

            <!-- Resilience4j -->
            <dependency>
                <groupId>io.github.resilience4j</groupId>
                <artifactId>resilience4j-spring-boot3</artifactId>
                <version>${resilience4j.version}</version>
            </dependency>

            <dependency>
                <groupId>io.github.resilience4j</groupId>
                <artifactId>resilience4j-circuitbreaker</artifactId>
                <version>${resilience4j.version}</version>
            </dependency>

            <dependency>
                <groupId>io.github.resilience4j</groupId>
                <artifactId>resilience4j-ratelimiter</artifactId>
                <version>${resilience4j.version}</version>
            </dependency>

            <dependency>
                <groupId>io.github.resilience4j</groupId>
                <artifactId>resilience4j-retry</artifactId>
                <version>${resilience4j.version}</version>
            </dependency>

            <dependency>
                <groupId>io.github.resilience4j</groupId>
                <artifactId>resilience4j-bulkhead</artifactId>
                <version>${resilience4j.version}</version>
            </dependency>

            <!-- Lombok -->
            <dependency>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
                <version>${lombok.version}</version>
                <scope>provided</scope>
            </dependency>

            <!-- MapStruct -->
            <dependency>
                <groupId>org.mapstruct</groupId>
                <artifactId>mapstruct</artifactId>
                <version>${mapstruct.version}</version>
            </dependency>

            <dependency>
                <groupId>org.mapstruct</groupId>
                <artifactId>mapstruct-processor</artifactId>
                <version>${mapstruct.version}</version>
                <scope>provided</scope>
            </dependency>

            <!-- SpringDoc OpenAPI -->
            <dependency>
                <groupId>org.springdoc</groupId>
                <artifactId>springdoc-openapi-starter-webmvc-ui</artifactId>
                <version>${springdoc-openapi.version}</version>
            </dependency>

            <dependency>
                <groupId>org.springdoc</groupId>
                <artifactId>springdoc-openapi-starter-webflux-ui</artifactId>
                <version>${springdoc-openapi.version}</version>
            </dependency>

            <!-- JWT -->
            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-api</artifactId>
                <version>${jjwt.version}</version>
            </dependency>

            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-impl</artifactId>
                <version>${jjwt.version}</version>
                <scope>runtime</scope>
            </dependency>

            <dependency>
                <groupId>io.jsonwebtoken</groupId>
                <artifactId>jjwt-jackson</artifactId>
                <version>${jjwt.version}</version>
                <scope>runtime</scope>
            </dependency>

            <!-- Jakarta Validation -->
            <dependency>
                <groupId>jakarta.validation</groupId>
                <artifactId>jakarta.validation-api</artifactId>
                <version>${jakarta-validation.version}</version>
            </dependency>

            <!-- Testcontainers -->
            <dependency>
                <groupId>org.testcontainers</groupId>
                <artifactId>testcontainers</artifactId>
                <version>${testcontainers.version}</version>
                <scope>test</scope>
            </dependency>

            <dependency>
                <groupId>org.testcontainers</groupId>
                <artifactId>postgresql</artifactId>
                <version>${testcontainers.version}</version>
                <scope>test</scope>
            </dependency>

            <dependency>
                <groupId>org.testcontainers</groupId>
                <artifactId>mongodb</artifactId>
                <version>${testcontainers.version}</version>
                <scope>test</scope>
            </dependency>

            <dependency>
                <groupId>org.testcontainers</groupId>
                <artifactId>kafka</artifactId>
                <version>${testcontainers.version}</version>
                <scope>test</scope>
            </dependency>

            <!-- REST Assured -->
            <dependency>
                <groupId>io.rest-assured</groupId>
                <artifactId>rest-assured</artifactId>
                <version>${rest-assured.version}</version>
                <scope>test</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>

    <build>
        <pluginManagement>
            <plugins>
                <plugin>
                    <groupId>org.springframework.boot</groupId>
                    <artifactId>spring-boot-maven-plugin</artifactId>
                    <configuration>
                        <excludes>
                            <exclude>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok</artifactId>
                            </exclude>
                        </excludes>
                    </configuration>
                </plugin>

                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <version>${maven-compiler-plugin.version}</version>
                    <configuration>
                        <source>${java.version}</source>
                        <target>${java.version}</target>
                        <annotationProcessorPaths>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok</artifactId>
                                <version>${lombok.version}</version>
                            </path>
                            <path>
                                <groupId>org.mapstruct</groupId>
                                <artifactId>mapstruct-processor</artifactId>
                                <version>${mapstruct.version}</version>
                            </path>
                            <path>
                                <groupId>org.projectlombok</groupId>
                                <artifactId>lombok-mapstruct-binding</artifactId>
                                <version>0.2.0</version>
                            </path>
                        </annotationProcessorPaths>
                    </configuration>
                </plugin>

                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-surefire-plugin</artifactId>
                    <version>${maven-surefire-plugin.version}</version>
                </plugin>
            </plugins>
        </pluginManagement>
    </build>

    <repositories>
        <repository>
            <id>spring-milestones</id>
            <name>Spring Milestones</name>
            <url>https://repo.spring.io/milestone</url>
            <snapshots>
                <enabled>false</enabled>
            </snapshots>
        </repository>
    </repositories>

</project>
```

---

## 📄 nextshop-common/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.nextshop</groupId>
        <artifactId>nextshop-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
        <relativePath>../nextshop-parent/pom.xml</relativePath>
    </parent>

    <artifactId>nextshop-common</artifactId>
    <packaging>jar</packaging>

    <name>NextShop Common</name>
    <description>Common utilities, exceptions, DTOs for NextShop</description>

    <dependencies>
        <!-- Spring Web (for @RestControllerAdvice) -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>

        <!-- Validation -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>

        <!-- Lombok -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <scope>provided</scope>
        </dependency>

        <!-- Jackson -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
        </dependency>

        <dependency>
            <groupId>com.fasterxml.jackson.datatype</groupId>
            <artifactId>jackson-datatype-jsr310</artifactId>
        </dependency>

        <!-- Slf4j -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
        </dependency>
    </dependencies>

</project>
```

---

## 📄 nextshop-common - Java Classes

### ErrorCodes.java
```java
package com.nextshop.common.constants;

public final class ErrorCodes {
    
    // General Errors
    public static final String INTERNAL_SERVER_ERROR = "NS-500";
    public static final String BAD_REQUEST = "NS-400";
    public static final String UNAUTHORIZED = "NS-401";
    public static final String FORBIDDEN = "NS-403";
    public static final String NOT_FOUND = "NS-404";
    public static final String CONFLICT = "NS-409";
    public static final String VALIDATION_ERROR = "NS-422";
    
    // Business Logic Errors
    public static final String RESOURCE_NOT_FOUND = "NS-1001";
    public static final String DUPLICATE_RESOURCE = "NS-1002";
    public static final String INVALID_REQUEST = "NS-1003";
    public static final String SERVICE_UNAVAILABLE = "NS-1004";
    
    // User Service Errors
    public static final String USER_NOT_FOUND = "NS-2001";
    public static final String USER_ALREADY_EXISTS = "NS-2002";
    public static final String INVALID_CREDENTIALS = "NS-2003";
    
    // Product Service Errors
    public static final String PRODUCT_NOT_FOUND = "NS-3001";
    public static final String INSUFFICIENT_STOCK = "NS-3002";
    
    // Order Service Errors
    public static final String ORDER_NOT_FOUND = "NS-4001";
    public static final String INVALID_ORDER_STATE = "NS-4002";
    
    // Payment Service Errors
    public static final String PAYMENT_FAILED = "NS-5001";
    public static final String PAYMENT_NOT_FOUND = "NS-5002";
    
    private ErrorCodes() {
        throw new AssertionError("Cannot instantiate constants class");
    }
}
```

### KafkaTopics.java
```java
package com.nextshop.common.constants;

public final class KafkaTopics {
    
    // User Events
    public static final String USER_REGISTERED = "user.registered";
    public static final String USER_UPDATED = "user.updated";
    
    // Order Events
    public static final String ORDER_CREATED = "order.created";
    public static final String ORDER_CONFIRMED = "order.confirmed";
    public static final String ORDER_CANCELLED = "order.cancelled";
    public static final String ORDER_SHIPPED = "order.shipped";
    public static final String ORDER_DELIVERED = "order.delivered";
    
    // Payment Events
    public static final String PAYMENT_INITIATED = "payment.initiated";
    public static final String PAYMENT_COMPLETED = "payment.completed";
    public static final String PAYMENT_FAILED = "payment.failed";
    
    // Inventory Events
    public static final String INVENTORY_RESERVED = "inventory.reserved";
    public static final String INVENTORY_RELEASED = "inventory.released";
    public static final String INVENTORY_UPDATED = "inventory.updated";
    
    // Product Events
    public static final String PRODUCT_CREATED = "product.created";
    public static final String PRODUCT_UPDATED = "product.updated";
    public static final String PRODUCT_DELETED = "product.deleted";
    
    // Notification Events
    public static final String NOTIFICATION_EMAIL = "notification.email";
    public static final String NOTIFICATION_SMS = "notification.sms";
    
    private KafkaTopics() {
        throw new AssertionError("Cannot instantiate constants class");
    }
}
```

### ServiceNames.java
```java
package com.nextshop.common.constants;

public final class ServiceNames {
    
    public static final String DISCOVERY_SERVICE = "nextshop-discovery";
    public static final String GATEWAY_SERVICE = "nextshop-gateway";
    public static final String USER_SERVICE = "nextshop-user-service";
    public static final String PRODUCT_SERVICE = "nextshop-product-service";
    public static final String ORDER_SERVICE = "nextshop-order-service";
    public static final String PAYMENT_SERVICE = "nextshop-payment-service";
    public static final String INVENTORY_SERVICE = "nextshop-inventory-service";
    public static final String NOTIFICATION_SERVICE = "nextshop-notification-service";
    public static final String RECOMMENDATION_SERVICE = "nextshop-recommendation-service";
    
    private ServiceNames() {
        throw new AssertionError("Cannot instantiate constants class");
    }
}
```

### ErrorResponse.java
```java
package com.nextshop.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {
    
    private String errorCode;
    private String message;
    private LocalDateTime timestamp;
    private String path;
    private List<ValidationError> validationErrors;
    
    public ErrorResponse(String errorCode, String message) {
        this.errorCode = errorCode;
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }
    
    public ErrorResponse(String errorCode, String message, String path) {
        this.errorCode = errorCode;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.path = path;
    }
}
```

### ValidationError.java
```java
package com.nextshop.common.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ValidationError {
    private String field;
    private String message;
    private Object rejectedValue;
}
```

### PageResponse.java
```java
package com.nextshop.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {
    private List<T> content;
    private int pageNumber;
    private int pageSize;
    private long totalElements;
    private int totalPages;
    private boolean last;
    private boolean first;
}
```

### BusinessException.java
```java
package com.nextshop.common.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    
    private final String errorCode;
    
    public BusinessException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
    
    public BusinessException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}
```

### ResourceNotFoundException.java
```java
package com.nextshop.common.exception;

import com.nextshop.common.constants.ErrorCodes;

public class ResourceNotFoundException extends BusinessException {
    
    public ResourceNotFoundException(String message) {
        super(ErrorCodes.RESOURCE_NOT_FOUND, message);
    }
    
    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(ErrorCodes.RESOURCE_NOT_FOUND, 
              String.format("%s not found with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
```

### DuplicateResourceException.java
```java
package com.nextshop.common.exception;

import com.nextshop.common.constants.ErrorCodes;

public class DuplicateResourceException extends BusinessException {
    
    public DuplicateResourceException(String message) {
        super(ErrorCodes.DUPLICATE_RESOURCE, message);
    }
    
    public DuplicateResourceException(String resourceName, String fieldName, Object fieldValue) {
        super(ErrorCodes.DUPLICATE_RESOURCE,
              String.format("%s already exists with %s: '%s'", resourceName, fieldName, fieldValue));
    }
}
```

### InvalidRequestException.java
```java
package com.nextshop.common.exception;

import com.nextshop.common.constants.ErrorCodes;

public class InvalidRequestException extends BusinessException {
    
    public InvalidRequestException(String message) {
        super(ErrorCodes.INVALID_REQUEST, message);
    }
}
```

### ServiceUnavailableException.java
```java
package com.nextshop.common.exception;

import com.nextshop.common.constants.ErrorCodes;

public class ServiceUnavailableException extends BusinessException {
    
    public ServiceUnavailableException(String serviceName) {
        super(ErrorCodes.SERVICE_UNAVAILABLE, 
              String.format("Service %s is currently unavailable", serviceName));
    }
    
    public ServiceUnavailableException(String serviceName, Throwable cause) {
        super(ErrorCodes.SERVICE_UNAVAILABLE,
              String.format("Service %s is currently unavailable", serviceName),
              cause);
    }
}
```

### GlobalExceptionHandler.java
```java
package com.nextshop.common.handler;

import com.nextshop.common.constants.ErrorCodes;
import com.nextshop.common.dto.ErrorResponse;
import com.nextshop.common.dto.ValidationError;
import com.nextshop.common.exception.BusinessException;
import com.nextshop.common.exception.DuplicateResourceException;
import com.nextshop.common.exception.InvalidRequestException;
import com.nextshop.common.exception.ResourceNotFoundException;
import com.nextshop.common.exception.ServiceUnavailableException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(
            ResourceNotFoundException ex, HttpServletRequest request) {
        log.error("Resource not found: {}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
                .errorCode(ErrorCodes.INTERNAL_SERVER_ERROR)
                .message("An unexpected error occurred")
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}
```

### DateTimeUtil.java
```java
package com.nextshop.common.util;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public final class DateTimeUtil {
    
    private static final DateTimeFormatter DEFAULT_FORMATTER = 
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    public static String format(LocalDateTime dateTime) {
        return dateTime != null ? dateTime.format(DEFAULT_FORMATTER) : null;
    }
    
    public static LocalDateTime parse(String dateTimeStr) {
        return dateTimeStr != null ? LocalDateTime.parse(dateTimeStr, DEFAULT_FORMATTER) : null;
    }
    
    public static LocalDateTime now() {
        return LocalDateTime.now(ZoneId.of("UTC"));
    }
    
    private DateTimeUtil() {
        throw new AssertionError("Cannot instantiate utility class");
    }
}
```

### JsonUtil.java
```java
package com.nextshop.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class JsonUtil {
    
    private static final ObjectMapper MAPPER = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    
    public static String toJson(Object obj) {
        try {
            return MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("Error converting object to JSON", e);
            return null;
        }
    }
    
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("Error parsing JSON to object", e);
            return null;
        }
    }
    
    private JsonUtil() {
        throw new AssertionError("Cannot instantiate utility class");
    }
}
```

---

## 📄 nextshop-config/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.nextshop</groupId>
        <artifactId>nextshop-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
        <relativePath>../nextshop-parent/pom.xml</relativePath>
    </parent>

    <artifactId>nextshop-config</artifactId>
    <packaging>jar</packaging>

    <n>NextShop Config Module</n>
    <description>Configuration templates for Spring Cloud Config</description>

    <dependencies>
        <!-- Spring Cloud Config Client -->
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-config</artifactId>
        </dependency>

        <!-- Spring Cloud Bootstrap -->
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-bootstrap</artifactId>
        </dependency>
    </dependencies>

</project>
```

### bootstrap.yml (Example for microservices)
```yaml
spring:
  application:
    name: ${SERVICE_NAME:nextshop-service}
  cloud:
    config:
      enabled: ${CONFIG_ENABLED:false}
      uri: ${CONFIG_SERVER_URI:http://localhost:8888}
      fail-fast: true
      retry:
        max-attempts: 6
        initial-interval: 1000
        multiplier: 1.1
        max-interval: 2000
  profiles:
    active: ${SPRING_PROFILES_ACTIVE:dev}

management:
  endpoints:
    web:
      exposure:
        include: health,info,refresh
```

### application.yml (Example)
```yaml
# This is a template - each service will override with specific values
server:
  port: ${SERVER_PORT:8080}

spring:
  application:
    name: ${SERVICE_NAME:nextshop-service}

eureka:
  client:
    enabled: ${EUREKA_ENABLED:true}
    serviceUrl:
      defaultZone: ${EUREKA_SERVER_URL:http://localhost:8761/eureka/}
    fetch-registry: true
    register-with-eureka: true
  instance:
    prefer-ip-address: true
    lease-renewal-interval-in-seconds: 10
    lease-expiration-duration-in-seconds: 30

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
  endpoint:
    health:
      show-details: always
  tracing:
    sampling:
      probability: 1.0
  zipkin:
    tracing:
      endpoint: ${ZIPKIN_URL:http://localhost:9411/api/v2/spans}

logging:
  level:
    root: INFO
    com.nextshop: DEBUG
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} - %msg%n"
```

### nextshop-config/README.md
```markdown
# NextShop Config Module

This module contains configuration templates and Spring Cloud Config client setup.

## Usage

Microservices should include this dependency and customize the `bootstrap.yml` and `application.yml` 
files according to their specific needs.

## Spring Cloud Config Server (Optional)

If you want to use centralized configuration:

1. Set up a Spring Cloud Config Server (separate application)
2. Store configs in Git repository
3. Enable config client in microservices by setting `spring.cloud.config.enabled=true`

For development, you can disable config server by keeping `spring.cloud.config.enabled=false` 
and using local `application.yml` files.
```

---

## 📄 nextshop-discovery/pom.xml

```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <parent>
        <groupId>com.nextshop</groupId>
        <artifactId>nextshop-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
        <relativePath>../nextshop-parent/pom.xml</relativePath>
    </parent>

    <artifactId>nextshop-discovery</artifactId>
    <packaging>jar</packaging>

    <n>NextShop Discovery Server</n>
    <description>Eureka Discovery Server for NextShop microservices</description>

    <dependencies>
        <!-- Eureka Server -->
        <dependency>
            <groupId>org.springframework.cloud</groupId>
            <artifactId>spring-cloud-starter-netflix-eureka-server</artifactId>
        </dependency>

        <!-- Actuator -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>

</project>
```

### DiscoveryServerApplication.java
```java
package com.nextshop.discovery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServerApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServerApplication.class, args);
    }
}
```

### application.yml
```yaml
server:
  port: 8761

spring:
  application:
    name: nextshop-discovery

eureka:
  instance:
    hostname: localhost
    prefer-ip-address: false
  client:
    register-with-eureka: false
    fetch-registry: false
    serviceUrl:
      defaultZone: http://${eureka.instance.hostname}:${server.port}/eureka/
  server:
    enable-self-preservation: false
    eviction-interval-timer-in-ms: 10000
    renewal-threshold-update-interval-ms: 15000

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: always

logging:
  level:
    com.netflix.eureka: INFO
    com.netflix.discovery: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

### Dockerfile
```dockerfile
FROM eclipse-temurin:17-jre-alpine

WORKDIR /app

COPY target/nextshop-discovery-*.jar app.jar

EXPOSE 8761

ENTRYPOINT ["java", "-jar", "app.jar"]

HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8761/actuator/health || exit 1
```

---

## 📄 docker-compose.yml (Root Level)

```yaml
version: '3.8'

services:
  # PostgreSQL Database
  postgres:
    image: postgres:16-alpine
    container_name: nextshop-postgres
    environment:
      POSTGRES_USER: nextshop
      POSTGRES_PASSWORD: nextshop123
      POSTGRES_DB: nextshop
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - nextshop-network
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U nextshop"]
      interval: 10s
      timeout: 5s
      retries: 5

  # MongoDB
  mongodb:
    image: mongo:7
    container_name: nextshop-mongodb
    environment:
      MONGO_INITDB_ROOT_USERNAME: nextshop
      MONGO_INITDB_ROOT_PASSWORD: nextshop123
    ports:
      - "27017:27017"
    volumes:
      - mongodb_data:/data/db
    networks:
      - nextshop-network
    healthcheck:
      test: echo 'db.runCommand("ping").ok' | mongosh localhost:27017/test --quiet
      interval: 10s
      timeout: 5s
      retries: 5

  # Redis
  redis:
    image: redis:7-alpine
    container_name: nextshop-redis
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    networks:
      - nextshop-network
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5

  # Kafka with KRaft (no Zookeeper needed)
  kafka:
    image: confluentinc/cp-kafka:7.5.0
    container_name: nextshop-kafka
    ports:
      - "9092:9092"
      - "9093:9093"
    environment:
      KAFKA_NODE_ID: 1
      KAFKA_PROCESS_ROLES: broker,controller
      KAFKA_LISTENERS: PLAINTEXT://0.0.0.0:9092,CONTROLLER://0.0.0.0:9093
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092
      KAFKA_CONTROLLER_LISTENER_NAMES: CONTROLLER
      KAFKA_LISTENER_SECURITY_PROTOCOL_MAP: CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT
      KAFKA_CONTROLLER_QUORUM_VOTERS: 1@localhost:9093
      KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR: 1
      KAFKA_TRANSACTION_STATE_LOG_REPLICATION_FACTOR: 1
      KAFKA_TRANSACTION_STATE_LOG_MIN_ISR: 1
      KAFKA_LOG_DIRS: /var/lib/kafka/data
      CLUSTER_ID: 'nextshop-kafka-cluster-01'
    volumes:
      - kafka_data:/var/lib/kafka/data
    networks:
      - nextshop-network
    healthcheck:
      test: kafka-broker-api-versions --bootstrap-server localhost:9092
      interval: 10s
      timeout: 10s
      retries: 5

  # Zipkin for Distributed Tracing
  zipkin:
    image: openzipkin/zipkin:latest
    container_name: nextshop-zipkin
    ports:
      - "9411:9411"
    networks:
      - nextshop-network
    environment:
      - STORAGE_TYPE=mem

  # Eureka Discovery Server
  discovery-server:
    build:
      context: ./nextshop-discovery
      dockerfile: Dockerfile
    container_name: nextshop-discovery
    ports:
      - "8761:8761"
    networks:
      - nextshop-network
    healthcheck:
      test: ["CMD", "wget", "--quiet", "--tries=1", "--spider", "http://localhost:8761/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 5
      start_period: 40s

volumes:
  postgres_data:
  mongodb_data:
  redis_data:
  kafka_data:

networks:
  nextshop-network:
    driver: bridge
```

---

## 📄 README.md (Root Level)

```markdown
# NextShop E-Commerce Platform

A production-grade, cloud-native e-commerce platform built with Spring Boot 3 microservices architecture.

## 🏗️ Architecture

- **Microservices Pattern**: Independent, bounded context services
- **Database Per Service**: PostgreSQL for transactional data, MongoDB for flexible schemas
- **Event-Driven**: Apache Kafka for async communication
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Distributed Tracing**: Zipkin + Spring Sleuth
- **Caching**: Redis for performance optimization
- **Resilience**: Resilience4j patterns (Circuit Breaker, Retry, Rate Limiter)

## 📋 Prerequisites

- **Java 17** or higher
- **Maven 3.8+**
- **Docker & Docker Compose** (for infrastructure)
- **IDE**: IntelliJ IDEA / Eclipse / VS Code with Java extensions

## 🚀 Getting Started

### Step 1: Clone the Repository

```bash
git clone https://github.com/yourorg/nextshop.git
cd nextshop
```

### Step 2: Build All Modules

```bash
cd nextshop-parent
mvn clean install
```

This will build:
- `nextshop-common`
- `nextshop-config`
- `nextshop-discovery`

### Step 3: Start Infrastructure Services

Start PostgreSQL, MongoDB, Redis, Kafka, and Zipkin:

```bash
docker-compose up -d postgres mongodb redis kafka zipkin
```

Wait for all services to be healthy:

```bash
docker-compose ps
```

### Step 4: Start Discovery Server

#### Option A: Using Docker

```bash
# Build the discovery server
cd nextshop-discovery
mvn clean package
cd ..

# Start discovery server
docker-compose up -d discovery-server
```

#### Option B: Running Locally

```bash
cd nextshop-discovery
mvn spring-boot:run
```

### Step 5: Verify Discovery Server

Open your browser and navigate to:
```
http://localhost:8761
```

You should see the Eureka Dashboard with no services registered yet (this is expected).

## 📊 Infrastructure URLs

| Service | URL | Purpose |
|---------|-----|---------|
| Eureka Dashboard | http://localhost:8761 | Service Discovery UI |
| Zipkin | http://localhost:9411 | Distributed Tracing |
| PostgreSQL | localhost:5432 | Relational Database |
| MongoDB | localhost:27017 | Document Database |
| Redis | localhost:6379 | Cache & Session Store |
| Kafka | localhost:9092 | Message Broker |

## 🗂️ Project Structure

```
nextshop/
├── nextshop-parent/          # Parent POM with dependency management
├── nextshop-common/          # Shared exceptions, DTOs, utilities
├── nextshop-config/          # Spring Cloud Config templates
├── nextshop-discovery/       # Eureka Server
└── docker-compose.yml        # Infrastructure services
```

## 🛠️ Technology Stack

| Category | Technology |
|----------|------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.0 |
| Build Tool | Maven |
| Service Discovery | Netflix Eureka |
| API Gateway | Spring Cloud Gateway |
| Databases | PostgreSQL 16, MongoDB 7 |
| Cache | Redis 7 |
| Message Broker | Apache Kafka 3.6 |
| Tracing | Zipkin, Spring Sleuth |
| Resilience | Resilience4j |
| Authentication | JWT |
| Documentation | SpringDoc OpenAPI |
| Utilities | Lombok, MapStruct |

## 📝 Development Guidelines

1. **Always start Discovery Server first** before any microservice
2. Each microservice should register with Eureka on startup
3. Use `nextshop-common` for shared code to avoid duplication
4. Follow hexagonal/clean architecture principles
5. Write integration tests using Testcontainers
6. Document APIs using SpringDoc annotations

## 🔄 Next Steps

Now that the foundation is ready, you can start developing business microservices:

1. User Service (Authentication & User Management)
2. Product Service (Product Catalog)
3. Order Service (Order Management)
4. Payment Service (Payment Processing)
5. Inventory Service (Stock Management)
6. Notification Service (Email/SMS)
7. Recommendation Service (ML-based recommendations)
8. API Gateway (Single entry point)

## 📚 Common Commands

```bash
# Build all modules
mvn clean install

# Build specific module
cd nextshop-discovery && mvn clean package

# Run tests
mvn test

# Start infrastructure
docker-compose up -d

# Stop infrastructure
docker-compose down

# View logs
docker-compose logs -f [service-name]

# Clean volumes (WARNING: deletes all data)
docker-compose down -v
```

## 🐛 Troubleshooting

### Discovery Server not starting
- Check if port 8761 is available
- Verify Java 17 is being used: `java -version`
- Check logs: `docker-compose logs discovery-server`

### Database connection issues
- Ensure PostgreSQL/MongoDB containers are healthy: `docker-compose ps`
- Check credentials in application.yml

### Kafka not ready
- Kafka takes ~30 seconds to start
- Verify: `docker-compose logs kafka`

## 📄 License

This project is licensed under the MIT License.

## 👥 Contributors

- Your Team Name

---

**Ready to build microservices!** 🚀
```

---

## ✅ Summary

You now have:

1. ✅ **nextshop-parent** - Complete parent POM with all dependencies
2. ✅ **nextshop-common** - Shared exceptions, DTOs, global error handling
3. ✅ **nextshop-config** - Spring Cloud Config client templates
4. ✅ **nextshop-discovery** - Eureka Server (ready to run)
5. ✅ **docker-compose.yml** - PostgreSQL, MongoDB, Redis, Kafka, Zipkin, Eureka
6. ✅ **Complete README** with step-by-step instructions

## 🎯 To Start:

```bash
# 1. Build all modules
cd nextshop-parent
mvn clean install

# 2. Start infrastructure
docker-compose up -d

# 3. Start Discovery Server
docker-compose up -d discovery-server

# 4. Verify at http://localhost:8761
```

Ready for business microservices! 🚀()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }
    
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(
            DuplicateResourceException ex, HttpServletRequest request) {
        log.error("Duplicate resource: {}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        
        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
    }
    
    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ErrorResponse> handleInvalidRequest(
            InvalidRequestException ex, HttpServletRequest request) {
        log.error("Invalid request: {}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ErrorResponse> handleServiceUnavailable(
            ServiceUnavailableException ex, HttpServletRequest request) {
        log.error("Service unavailable: {}", ex.getMessage(), ex);
        
        ErrorResponse error = ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(error);
    }
    
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex, HttpServletRequest request) {
        log.error("Business exception: {}", ex.getMessage());
        
        ErrorResponse error = ErrorResponse.builder()
                .errorCode(ex.getErrorCode())
                .message(ex.getMessage())
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .build();
        
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(
            MethodArgumentNotValidException ex, HttpServletRequest request) {
        log.error("Validation error: {}", ex.getMessage());
        
        List<ValidationError> validationErrors = new ArrayList<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            Object rejectedValue = ((FieldError) error).getRejectedValue();
            validationErrors.add(new ValidationError(fieldName, errorMessage, rejectedValue));
        });
        
        ErrorResponse error = ErrorResponse.builder()
                .errorCode(ErrorCodes.VALIDATION_ERROR)
                .message("Validation failed")
                .timestamp(LocalDateTime.now())
                .path(request.getRequestURI())
                .validationErrors(validationErrors)
                .build();
        
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(error);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex, HttpServletRequest request) {
        log.error("Unexpected error occurred", ex);
        
        ErrorResponse error = ErrorResponse.builder