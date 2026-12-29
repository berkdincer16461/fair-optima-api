package com.fairoptima.validation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * PATCH modellerinde "alan gönderilmedi" ile "alan null gönderildi" durumlarını ayırır.
 * İkincisi {@link com.fairoptima.config.PatchNullGuard} tarafından 400 ile reddedilir.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface RejectExplicitNulls {
}
