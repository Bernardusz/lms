package io.github.bernardusz.lms.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "lms")
public record LmsProperties(
    School school,
    Theme theme,
    Auth auth,
    Google google
) {
    public record School(
        String name,
        String shortName,
        String academicYear,
        String logoPath,
        String googleFontsUrl
    ) {
    }

    public record Theme(
        String primary,
        String secondary,
        String tertiary,
        String primaryFgLight,
        String primaryFgDark,
        String secondaryFgLight,
        String secondaryFgDark,
        String primaryBgLight,
        String primaryBgDark,
        String secondaryBgLight,
        String secondaryBgDark,
        String fontPrimary,
        String fontSecondary
    ) {
    }

    public record Auth(
        List<String> allowedEmailDomains,
        List<String> initialAdminEmails,
        List<String> allowedEmails
    ) {
    }

    public record Google(
        String pickerApiKey,
        String cloudProjectNumber,
        String clientSecret,
        String clientId
    ) {
    }
}
