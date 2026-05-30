package com.mu.annotation;

import com.mu.pojo.entity.OperationLog;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Log {

    /** 日志类型 */
    String type() default OperationLog.TYPE_OPERATION;

    /** 操作类型 */
    String operation();

    /** 操作对象 */
    String target() default "";

    /** 描述 */
    String desc() default "";
}
