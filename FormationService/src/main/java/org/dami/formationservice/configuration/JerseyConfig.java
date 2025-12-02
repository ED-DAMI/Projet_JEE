package org.dami.formationservice.configuration;



import org.glassfish.jersey.server.ResourceConfig;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JerseyConfig extends ResourceConfig {
    public JerseyConfig() {
        packages("org.dami.formationservice.resources");
        register(CorsFilter.class);
        register(RequestLoggingFilter.class);

    }
}
