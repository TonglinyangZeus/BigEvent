package com.Cuz.anno;

import com.Cuz.validation.StateValidation;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = { StateValidation.class })
public @interface State {
    // 提供校验失败后提示信息
    String message() default "状态只能是已发布或草稿";
    // 指定分组
    Class<?>[] groups() default {};
    // 负载
    Class<? extends Payload>[] payload() default {};
}
