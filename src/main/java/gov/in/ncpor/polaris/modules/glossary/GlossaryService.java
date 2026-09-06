package gov.in.ncpor.polaris.modules.glossary;

import gov.in.ncpor.polaris.modules.glossary.dto.GlossaryTermResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * Authoritative glossary service for polar and cryospheric terminology,
 * providing definitions, Hindi translations, phonetic pronunciation guides,
 * and cross-references to polar datasets and research stations.
 */
@Service
public class GlossaryService {

    private static final Logger log = LoggerFactory.getLogger(GlossaryService.class);

    private final Map<String, GlossaryTermResponse> termCatalog = new LinkedHashMap<>();

    public GlossaryService() {
        initializeCatalog();
    }

    private void initializeCatalog() {
        // 1. Albedo
        registerTerm(new GlossaryTermResponse(
                "Albedo",
                "albedo",
                "The fraction of incident solar electromagnetic radiation diffusely reflected from a surface. Fresh Antarctic snow has an exceptionally high albedo of 0.80–0.90, reflecting most solar heat back to space, while bare glacial ice ranges from 0.30–0.50 and open polar seawater absorbs over 93% (albedo ~0.06).",
                "Radiation & Thermodynamics",
                "धवलता (Albedo)",
                "धवलता",
                "al-BEE-doh",
                List.of("NCPOR-ANT-AWS-RAD", "NCPOR-HIM-SW-ALB", "NCPOR-ARC-SOLAR-01"),
                List.of("Bharati", "Maitri", "Himadri", "Himansh"),
                List.of("radiation", "reflectivity", "snow", "energy balance")
        ));

        // 2. Cryoconite
        registerTerm(new GlossaryTermResponse(
                "Cryoconite",
                "cryoconite",
                "Airborne dust, mineral silt, refractory black carbon, and photosynthetic microbial aggregates (cyanobacteria and algae) deposited on snow and ice surfaces. Cryoconite darkens glacial surfaces, dramatically reducing albedo and melting cylindrical depressions known as cryoconite holes.",
                "Glaciology & Biogeochemistry",
                "क्रायोकोनाइट",
                "क्रायोकोनाइट",
                "kry-OCK-uh-nyte",
                List.of("NCPOR-ARC-BIO-CRYO", "NCPOR-HIM-DUST-02"),
                List.of("Himadri", "Himansh"),
                List.of("microbiology", "albedo decay", "glacier melt", "aerosols")
        ));

        // 3. Katabatic Wind
        registerTerm(new GlossaryTermResponse(
                "Katabatic Wind",
                "katabatic-wind",
                "A high-density, gravity-driven downslope wind that develops when surface air over the elevated Antarctic continental ice sheet cools through radiational loss, becoming extremely dense and cascading down steep coastal slopes toward sea level, frequently exceeding blizzard velocities of 100–150 km/h.",
                "Atmospheric Sciences & Meteorology",
                "अवरोही पवन (कैटाबेटिक पवन)",
                "अवरोही पवन",
                "cat-uh-BAT-ik wind",
                List.of("NCPOR-ANT-AWS-WIND-01", "NCPOR-MET-BLIZZARD-LOG"),
                List.of("Bharati", "Maitri"),
                List.of("meteorology", "wind", "gravity drainage", "blizzard")
        ));

        // 4. Nunatak
        registerTerm(new GlossaryTermResponse(
                "Nunatak",
                "nunatak",
                "An exposed, barren rocky peak, mountain ridge, or cliff protruding above the surrounding ice sheet or glacial ice cap. Nunataks serve as vital navigational landmarks, geodetic bedrock benchmark stations, and ice-free ecological refuges for lichen and snow petrels.",
                "Geomorphology & Geology",
                "नूनाटाक",
                "नूनाटाक",
                "NOO-nuh-tak",
                List.of("NCPOR-ANT-GEO-ROCK-04", "NCPOR-GPS-CRUSTAL-DEF"),
                List.of("Maitri", "Bharati"),
                List.of("bedrock", "geology", "ice sheet", "geodesy")
        ));

        // 5. Calving
        registerTerm(new GlossaryTermResponse(
                "Calving",
                "calving",
                "The mechanical fracturing, progressive cleft propagation, and abrupt detachment of large ice blocks from the terminus of a tidewater glacier or the edge of a floating ice shelf into the ocean or a lake, generating icebergs and producing massive seismic and acoustic ocean signals.",
                "Glaciology & Ocean Dynamics",
                "हिमानी विखंडन (काविंग)",
                "हिमानी विखंडन",
                "KAL-ving",
                List.of("NCPOR-ARC-FJORD-SEISMIC", "NCPOR-ANT-ICE-SHELF-MON"),
                List.of("Himadri", "IndARC", "Bharati"),
                List.of("iceberg", "glacier terminus", "ice shelf", "seismic")
        ));

        // 6. IndARC
        registerTerm(new GlossaryTermResponse(
                "IndARC",
                "indarc",
                "India's pioneering multi-sensor moored oceanographic underwater observatory deployed in 2014 at a depth of 192 meters in the Kongsfjorden fjord, Svalbard, Arctic. It records year-round continuous physical, chemical, and biological ocean parameters, including Atlantic water intrusion and thermohaline stratification.",
                "Oceanography & Arctic Observatories",
                "इंडआर्क वेधशाला",
                "इंडआर्क",
                "ind-ARK",
                List.of("NCPOR-ARC-INDARC-CTD-2024", "NCPOR-ARC-ADCP-CURRENTS"),
                List.of("IndARC", "Himadri"),
                List.of("observatory", "mooring", "oceanography", "Arctic fjord")
        ));

        // 7. Firn Core
        registerTerm(new GlossaryTermResponse(
                "Firn Core",
                "firn-core",
                "A cylindrical core sampled from firn—granular, compacted snow from past winter seasons that has survived summer melt but has not yet consolidated into impermeable glacial ice (density typically 0.4 to 0.8 g/cm³). Firn cores contain trapped paleo-atmospheric air bubbles and isotopic climate archives.",
                "Paleoclimatology & Ice Core Science",
                "फिर्न कोर",
                "फिर्न कोर",
                "FIRN kor",
                List.of("NCPOR-ICE-CORE-ISOTOPE-01", "NCPOR-ANT-DENSITY-PROFILE"),
                List.of("Bharati", "Maitri", "Himansh"),
                List.of("ice core", "paleoclimate", "compaction", "isotopes")
        ));

        // 8. Mass Balance
        registerTerm(new GlossaryTermResponse(
                "Mass Balance",
                "mass-balance",
                "The net algebraic difference between total mass accumulation (snowfall, rime, avalanching) and total mass ablation (melting, sublimation, wind deflation, calving) on a glacier or ice sheet over a defined annual balance year, usually quantified in meters of water equivalent (m w.e.).",
                "Glaciology & Cryospheric Mass Budget",
                "द्रव्यमान संतुलन",
                "द्रव्यमान संतुलन",
                "MASS BAL-uhns",
                List.of("NCPOR-HIM-MB-SUTRI-DHAKA", "NCPOR-HIM-MB-SAMUDRA-TAPU"),
                List.of("Himansh"),
                List.of("glacier budget", "accumulation", "ablation", "water equivalent")
        ));

        // 9. Blue Ice
        registerTerm(new GlossaryTermResponse(
                "Blue Ice",
                "blue-ice",
                "Extremely dense, coarse-grained, air-bubble-depleted glacial ice formed under intense overburden pressure. Because water molecules absorb red and yellow wavelengths of visible light, transmitted and scattered light emerges with a vivid cyan-blue hue. Blue ice areas in Antarctica frequently host natural meteorite concentration fields.",
                "Cryospheric Optics & Glaciology",
                "नीली बर्फ (ब्लू आइस)",
                "नीली बर्फ",
                "BLOO eys",
                List.of("NCPOR-ANT-BLUEICE-RUNWAY", "NCPOR-METEORITE-SURVEY-01"),
                List.of("Maitri", "Bharati"),
                List.of("optics", "meteorites", "runway", "compression")
        ));

        // 10. Polynya
        registerTerm(new GlossaryTermResponse(
                "Polynya",
                "polynya",
                "A non-linear area of persistently open water or thin ice surrounded by pack ice or ice shelves in polar oceans. Polynyas are formed either by sensible heat (upwelling warm water) or latent heat (divergent katabatic winds driving ice away from the coast), acting as focal points for marine ecosystems.",
                "Oceanography & Sea Ice Dynamics",
                "पॉलीन्या (मुक्त जल क्षेत्र)",
                "पॉलीन्या",
                "poh-LIN-yuh",
                List.of("NCPOR-ANT-POLYNYA-HEATFLUX", "NCPOR-SO-PHYTO-BLOOM"),
                List.of("Bharati", "Maitri"),
                List.of("sea ice", "open water", "brine rejection", "ecosystem")
        ));

        // 11. Permafrost
        registerTerm(new GlossaryTermResponse(
                "Permafrost",
                "permafrost",
                "Ground (soil, sediment, or bedrock including ice and organic material) that remains at or below 0°C (32°F) continuously for at least two consecutive years. The overlying seasonal active layer thaws in summer and refreezes in winter, with thaw depth heavily monitored in Svalbard and the Himalayas.",
                "Geocryology & Periglacial Processes",
                "पर्माफ्रॉस्ट (स्थायी तुषारभूमि)",
                "पर्माफ्रॉस्ट",
                "PER-muh-frost",
                List.of("NCPOR-HIM-PERMAFROST-BOREHOLE", "NCPOR-ARC-ACTIVELAYER"),
                List.of("Himansh", "Himadri"),
                List.of("geocryology", "active layer", "thawing", "slope stability")
        ));

        // 12. Sastrugi
        registerTerm(new GlossaryTermResponse(
                "Sastrugi",
                "sastrugi",
                "Sharp, irregular, wind-carved parallel ridges and grooves sculpted on snow surfaces by persistent directional winds and saltating snow grains. Sastrugi orient parallel to the prevailing wind direction, serving as natural indicators of long-term katabatic flow across Antarctica.",
                "Surface Snow Morphology",
                "सास्त्रूगी",
                "सास्त्रूगी",
                "sas-TROO-gee",
                List.of("NCPOR-ANT-SNOW-SURFACE-ROUGHNESS"),
                List.of("Bharati", "Maitri"),
                List.of("snow morphology", "katabatic", "wind erosion", "antarctic traverse")
        ));
    }

    private void registerTerm(GlossaryTermResponse term) {
        termCatalog.put(term.slug().toLowerCase(Locale.ROOT), term);
    }

    /**
     * Lists glossary terms sorted alphabetically, with optional search and category filters.
     */
    public List<GlossaryTermResponse> getTerms(String search, String category) {
        return termCatalog.values().stream()
                .filter(item -> {
                    if (category != null && !category.isBlank()) {
                        if (!item.category().toLowerCase(Locale.ROOT).contains(category.trim().toLowerCase(Locale.ROOT))) {
                            return false;
                        }
                    }
                    if (search != null && !search.isBlank()) {
                        String q = search.trim().toLowerCase(Locale.ROOT);
                        boolean matchesTerm = item.term().toLowerCase(Locale.ROOT).contains(q);
                        boolean matchesDef = item.definition().toLowerCase(Locale.ROOT).contains(q);
                        boolean matchesHindi = item.hindiTranslation().toLowerCase(Locale.ROOT).contains(q)
                                || item.hindiScript().contains(search.trim());
                        boolean matchesTags = item.tags().stream().anyMatch(t -> t.toLowerCase(Locale.ROOT).contains(q));
                        return matchesTerm || matchesDef || matchesHindi || matchesTags;
                    }
                    return true;
                })
                .sorted(Comparator.comparing(GlossaryTermResponse::term, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /**
     * Retrieves a single glossary term by name or slug.
     */
    public GlossaryTermResponse getTerm(String termOrSlug) {
        if (termOrSlug == null || termOrSlug.isBlank()) {
            throw new NoSuchElementException("Term identifier must not be empty");
        }
        String key = termOrSlug.trim().toLowerCase(Locale.ROOT).replace(' ', '-');

        if (termCatalog.containsKey(key)) {
            return termCatalog.get(key);
        }

        // Secondary search by matching term name
        return termCatalog.values().stream()
                .filter(t -> t.term().equalsIgnoreCase(termOrSlug.trim())
                        || t.slug().equalsIgnoreCase(termOrSlug.trim()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Glossary term not found: " + termOrSlug));
    }
}
