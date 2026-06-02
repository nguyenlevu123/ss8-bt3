package com.re.payment.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a service method as requiring MANAGER role approval.
 * The AOP Aspect will intercept this annotation and validate
 * the X-Role header from the incoming HTTP request.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireManagerApproval {
}
