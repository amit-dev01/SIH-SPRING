package gov.in.ncpor.polaris.modules.vaani.dto;

import java.util.Arrays;
import java.util.Optional;

/**
 * Authoritative enum for the 9 designated official and outreach languages
 * supported by the NCPOR Vaani localization and speech synthesis system.
 */
public enum SupportedLanguage {
    HI("hi", "Hindi", "हिन्दी", "hi-IN"),
    TA("ta", "Tamil", "தமிழ்", "ta-IN"),
    TE("te", "Telugu", "తెలుగు", "te-IN"),
    BN("bn", "Bengali", "বাংলা", "bn-IN"),
    MR("mr", "Marathi", "मराठी", "mr-IN"),
    KN("kn", "Kannada", "ಕನ್ನಡ", "kn-IN"),
    GU("gu", "Gujarati", "ગુજરાતી", "gu-IN"),
    ML("ml", "Malayalam", "മലയാളം", "ml-IN"),
    EN("en", "English", "English", "en-IN");

    private final String code;
    private final String englishName;
    private final String nativeName;
    private final String speechCode;

    SupportedLanguage(String code, String englishName, String nativeName, String speechCode) {
        this.code = code;
        this.englishName = englishName;
        this.nativeName = nativeName;
        this.speechCode = speechCode;
    }

    public String getCode() {
        return code;
    }

    public String getEnglishName() {
        return englishName;
    }

    public String getNativeName() {
        return nativeName;
    }

    public String getSpeechCode() {
        return speechCode;
    }

    public static Optional<SupportedLanguage> fromCode(String code) {
        if (code == null || code.isBlank()) {
            return Optional.empty();
        }
        String clean = code.trim().toLowerCase();
        return Arrays.stream(values())
                .filter(lang -> lang.code.equalsIgnoreCase(clean)
                        || clean.startsWith(lang.code + "-")
                        || clean.startsWith(lang.code + "_"))
                .findFirst();
    }

    public static SupportedLanguage fromCodeOrDefault(String code, SupportedLanguage defaultLang) {
        return fromCode(code).orElse(defaultLang != null ? defaultLang : EN);
    }
}
