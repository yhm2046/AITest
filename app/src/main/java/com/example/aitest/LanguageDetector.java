package com.example.aitest;

import java.util.HashMap;
import java.util.Map;

public class LanguageDetector {

    private static final Map<String, String> LANGUAGE_MAP = new HashMap<>();

    static {
        LANGUAGE_MAP.put("en", "英语");
        LANGUAGE_MAP.put("zh", "中文");
        LANGUAGE_MAP.put("zh_CN", "简体中文");
        LANGUAGE_MAP.put("zh_TW", "繁体中文");
        LANGUAGE_MAP.put("ja", "日语");
        LANGUAGE_MAP.put("ko", "韩语");
        LANGUAGE_MAP.put("es", "西班牙语");
        LANGUAGE_MAP.put("fr", "法语");
        LANGUAGE_MAP.put("de", "德语");
        LANGUAGE_MAP.put("ru", "俄语");
        LANGUAGE_MAP.put("ar", "阿拉伯语");
        LANGUAGE_MAP.put("pt", "葡萄牙语");
        LANGUAGE_MAP.put("it", "意大利语");
        LANGUAGE_MAP.put("vi", "越南语");
        LANGUAGE_MAP.put("th", "泰语");
    }

    public DetectionResult detectLanguage(String text) {
        if (text == null || text.isEmpty()) {
            return new DetectionResult("unknown", "未知", 0.0);
        }

        // 简单的语言检测逻辑
        String detectedLang = detectByCharacters(text);
        String languageName = LANGUAGE_MAP.getOrDefault(detectedLang, "未知语言");
        double confidence = calculateConfidence(text, detectedLang);

        return new DetectionResult(detectedLang, languageName, confidence);
    }

    private String detectByCharacters(String text) {
        int chineseCount = 0;
        int japaneseCount = 0;
        int koreanCount = 0;
        int arabicCount = 0;
        int cyrillicCount = 0;
        int latinCount = 0;

        for (char c : text.toCharArray()) {
            if (isChinese(c)) {
                chineseCount++;
            } else if (isJapanese(c)) {
                japaneseCount++;
            } else if (isKorean(c)) {
                koreanCount++;
            } else if (isArabic(c)) {
                arabicCount++;
            } else if (isCyrillic(c)) {
                cyrillicCount++;
            } else if (Character.isLetter(c)) {
                latinCount++;
            }
        }

        int max = Math.max(Math.max(Math.max(chineseCount, japaneseCount), koreanCount),
                Math.max(Math.max(arabicCount, cyrillicCount), latinCount));

        if (max == 0) return "unknown";

        if (max == chineseCount) return "zh_CN";
        if (max == japaneseCount) return "ja";
        if (max == koreanCount) return "ko";
        if (max == arabicCount) return "ar";
        if (max == cyrillicCount) return "ru";
        if (max == latinCount) return "en";

        return "en";
    }

    private boolean isChinese(char c) {
        return c >= 0x4E00 && c <= 0x9FFF;
    }

    private boolean isJapanese(char c) {
        return (c >= 0x3040 && c <= 0x309F) || (c >= 0x30A0 && c <= 0x30FF);
    }

    private boolean isKorean(char c) {
        return c >= 0xAC00 && c <= 0xD7AF;
    }

    private boolean isArabic(char c) {
        return c >= 0x0600 && c <= 0x06FF;
    }

    private boolean isCyrillic(char c) {
        return c >= 0x0400 && c <= 0x04FF;
    }

    private double calculateConfidence(String text, String language) {
        if (text.length() < 5) return 0.6;
        if (text.length() < 10) return 0.75;
        return Math.min(0.99, 0.8 + (text.length() * 0.01));
    }

    public static class DetectionResult {
        private String languageCode;
        private String languageName;
        private double confidence;

        public DetectionResult(String languageCode, String languageName, double confidence) {
            this.languageCode = languageCode;
            this.languageName = languageName;
            this.confidence = confidence;
        }

        public String getLanguageCode() {
            return languageCode;
        }

        public String getLanguageName() {
            return languageName;
        }

        public double getConfidence() {
            return confidence;
        }
    }
}