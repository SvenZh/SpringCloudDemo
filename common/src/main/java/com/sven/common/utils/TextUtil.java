package com.sven.common.utils;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Component
public class TextUtil {
    private static Map<String, TranslationItem> localization = new ConcurrentHashMap<>();

    public static Map<String, TranslationItem> getLocalization() {
        return localization;
    }

    public static void setLocalization(Map<String, TranslationItem> localization) {
        TextUtil.localization = localization;
    }

    public static String getMessage(String key, String local) {
        LangText text = localization.get(key).getMessage().stream().filter(item -> item.getLang().equals(local))
                .findFirst().orElseGet(LangText::new);
        return text.getText();
    }

    @Getter 
    @Setter 
    public static class TranslationItem {
        private List<LangText> message;
    }

    @Getter 
    @Setter 
    public static class LangText {
        private String lang;
        private String text;
    }

}
