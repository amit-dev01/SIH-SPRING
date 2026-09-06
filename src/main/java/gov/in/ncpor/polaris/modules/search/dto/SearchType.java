package gov.in.ncpor.polaris.modules.search.dto;

import java.util.Locale;

public enum SearchType {
    ALL,
    EXPEDITIONS,
    PUBLICATIONS,
    MEDIA,
    DATASETS;

    public static SearchType fromString(String val) {
        if (val == null || val.isBlank()) {
            return ALL;
        }
        try {
            return SearchType.valueOf(val.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return ALL;
        }
    }
}
