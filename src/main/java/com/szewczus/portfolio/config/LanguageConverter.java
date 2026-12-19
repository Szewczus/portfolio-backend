package com.szewczus.portfolio.config;

import com.szewczus.portfolio.api.model.Language;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

/** Reads "pl" and "en" from query parameters, as defined in openapi.yaml. */
@Component
public class LanguageConverter implements Converter<String, Language> {

    @Override
    public Language convert(String source) {
        return Language.fromValue(source);
    }
}
