package io.github.bernardusz.lms.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class GlobalTemplateModelAdvice {
    private final LmsProperties lmsProperties;

    public GlobalTemplateModelAdvice(LmsProperties lmsProperties) {
        this.lmsProperties = lmsProperties;
    }

    @ModelAttribute("lms")
    public LmsProperties lms() {
        return lmsProperties;
    }
}
