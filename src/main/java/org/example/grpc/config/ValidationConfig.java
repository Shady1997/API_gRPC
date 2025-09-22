package org.example.grpc.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.Validation;

/**
 * Configuration class for Jakarta Validation (Bean Validation)
 * <p>
 * This configuration ensures that validation annotations work properly
 * across the application, including JPA entity validation and manual validation.
 */
@Configuration
public class ValidationConfig {

    /**
     * Creates a Validator bean for manual validation operations
     * This can be injected into services for validating objects programmatically
     *
     * @return Validator instance
     */
    @Bean
    public Validator validator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        return factory.getValidator();
    }
}

/**
 * Alternative validation configuration if you need custom validation messages
 * or validation groups
 */
/*
@Configuration
public class ValidationConfig {

    @Bean
    public LocalValidatorFactoryBean validator() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.setValidationMessageSource(messageSource());
        return validator;
    }

    @Bean
    public MessageSource messageSource() {
        ResourceBundleMessageSource messageSource = new ResourceBundleMessageSource();
        messageSource.setBasename("validation");
        messageSource.setDefaultEncoding("UTF-8");
        return messageSource;
    }
}
*/