package com.example.cinema.api.shared.fixtures;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import org.springframework.security.test.context.support.WithSecurityContext;

@Retention(RetentionPolicy.RUNTIME)
@WithSecurityContext(factory = WithMockAuthenticatedUserSecurityContextFactory.class)
public @interface WithMockAuthenticatedUser {
    String username() default "admin@example.com";

    String[] roles() default {"SUPER_ADMIN"};

    long cinemaId() default -1L;
}
