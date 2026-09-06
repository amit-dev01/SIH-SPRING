package gov.in.ncpor.polaris.modules.knowledge;

import gov.in.ncpor.polaris.modules.knowledge.dto.KnowledgeArticleResponse;
import gov.in.ncpor.polaris.modules.knowledge.dto.KnowledgeArticleSummary;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Authoritative educational knowledge service delivering in-depth scientific treatises
 * on polar dynamics, cryospheric monitoring, atmospheric chemistry, and expedition history.
 */
@Service
public class KnowledgeService {

    private static final Logger log = LoggerFactory.getLogger(KnowledgeService.class);

    private final Map<String, KnowledgeArticleResponse> articleCatalog = new LinkedHashMap<>();

    public KnowledgeService() {
        initializeCatalog();
    }

    private void initializeCatalog() {
        // 1. Understanding Antarctic Sea-Ice Dynamics and Global Climate Teleconnections
        articleCatalog.put("understanding-antarctic-sea-ice-dynamics", new KnowledgeArticleResponse(
                "know-001",
                "understanding-antarctic-sea-ice-dynamics",
                "Understanding Antarctic Sea-Ice Dynamics and Global Climate Teleconnections",
                "How Southern Ocean cryospheric shifts govern global thermohaline circulation and the Indian Monsoon",
                "CLIMATE_TELECONNECTIONS",
                "ANTARCTIC",
                12,
                "Dr. Rahul Mohan & NCPOR Ocean-Atmosphere Team",
                LocalDate.of(2025, 11, 14),
                "A comprehensive synthesis of Antarctic sea-ice extent, katabatic wind stress curl, and the thermodynamic teleconnection pathways coupling the Southern Ocean to the Indian Summer Monsoon Rainfall (ISMR).",
                """
                # Understanding Antarctic Sea-Ice Dynamics and Global Climate Teleconnections
                
                ## 1. Introduction: The Southern Ocean Climate Engine
                The Antarctic sea-ice cover constitutes one of the most dynamic seasonal features on Earth. Expanding from an austral summer minimum of approximately 2-3 million square kilometers in February to an austral winter maximum exceeding 18-20 million square kilometers in September, this vast frozen mantle acts as a critical hemispheric heat shield and deep-ocean ventilation engine.
                
                Antarctic sea ice governs the global climate through three primary mechanisms:
                1. **Planetary Albedo Modulation**: Fresh sea ice and overlying snow reflect 80-90% of incident solar irradiance back to space, compared to open polar ocean water which absorbs upwards of 93%.
                2. **Dense Water Mass Formation**: During winter congelation ice growth, brine rejection produces dense, saline Antarctic Bottom Water (AABW), which cascades down the continental slope to drive the lower limb of the Atlantic Meridional Overturning Circulation (AMOC).
                3. **Atmospheric Teleconnections**: Perturbations in Southern Ocean surface boundary conditions modulate the Southern Annular Mode (SAM) and launch Rossby wave trains that cross the equator.
                
                ---
                
                ## 2. Sea-Ice Trends, Polynyas, and Katabatic Wind Forcing
                Unlike Arctic sea ice, which has experienced persistent decadal declines, Antarctic sea ice exhibited modest positive extent anomalies until 2016, followed by unprecedented record lows between 2022 and 2024.
                
                ### The Role of Katabatic Winds
                High-velocity katabatic winds, originating over the high Antarctic ice sheet and funneled through coastal glaciers near stations like **Bharati** (Larsemann Hills) and **Maitri** (Schirmacher Oasis), mechanically drive newly formed sea ice away from the Antarctic coastline. This process maintains persistent **coastal latent heat polynyas**—veritable "sea-ice factories" where continuous freeze-up, brine ejection, and localized oceanic convection occur throughout the polar night.
                
                ---
                
                ## 3. Teleconnections to the Indian Summer Monsoon (ISMR)
                NCPOR atmospheric scientists have established empirical and dynamical linkages between Southern Ocean sea-ice anomalies and the Indian Summer Monsoon (ISMR):
                - **Cross-Equatorial Pressure Gradients**: Variations in the Mascarene High intensity are teleconnected to austral autumn sea-ice anomalies off Queen Maud Land and the Prydz Bay sector.
                - **Inter-Hemispheric Wave Guides**: Anomalous sea-ice retreat enhances localized sensible and latent heat fluxes, perturbing the Southern Polar Jet and initiating quasi-stationary planetary wave trains that modulate moisture transport across the Arabian Sea into peninsular India.
                
                ---
                
                ## 4. Observations from Bharati and Southern Ocean Cruisers
                India's long-term observations using Automated Weather Stations (AWS), Argo profiling floats, and satellite microwave radiometry provide benchmark in-situ data to validate Coupled Model Intercomparison Project (CMIP6) simulations, ensuring reliable climate projections for the Global South.
                """,
                List.of("Sea Ice", "Teleconnections", "Southern Ocean", "Monsoon", "Bharati", "Albedo"),
                List.of(
                        "Antarctic sea ice fluctuates between 3 and 19 million km² annually, modulating global albedo.",
                        "Brine rejection during sea ice formation generates Antarctic Bottom Water (AABW), driving global thermohaline circulation.",
                        "Southern Ocean sea-ice variations modulate the Mascarene High and cross-equatorial moisture flux to the Indian Summer Monsoon.",
                        "Indian Antarctic stations Bharati and Maitri maintain continuous surface radiation and meteorological monitoring networks."
                ),
                List.of("bharati", "maitri"),
                "https://ncpor.res.in/images/knowledge/antarctic-sea-ice.jpg"
        ));

        // 2. Four Decades of India's Polar Research Programme: From Dakshin Gangotri to Bharati
        articleCatalog.put("four-decades-indias-polar-research-programme", new KnowledgeArticleResponse(
                "know-002",
                "four-decades-indias-polar-research-programme",
                "Four Decades of India's Polar Research Programme: From Dakshin Gangotri to Bharati",
                "The scientific and operational saga of India's permanent presence in Antarctica, Arctic, and the Himalayas",
                "EXPEDITIONS_HISTORY",
                "ANTARCTIC",
                15,
                "Dr. Thamban Meloth & NCPOR Polar Expedition Directorate",
                LocalDate.of(2025, 9, 20),
                "A definitive historical and scientific retrospective celebrating over 40 years of Indian polar science expeditions, spanning the inaugural 1981 mission, winterings at Maitri, and the ultra-modern architecture of Bharati Station.",
                """
                # Four Decades of India's Polar Research Programme: From Dakshin Gangotri to Bharati
                
                ## 1. Genesis: The 1981 Operation Gangotri
                In December 1981, under the scientific leadership of Dr. S.Z. Qasim and the visionary backing of Prime Minister Indira Gandhi, India embarked on its first scientific expedition to Antarctica aboard the chartered icebreaker *MV Polar Circle*. The expedition's landing on the Princess Astrid Coast marked India's official entry into the elite group of polar-faring nations, culminating in India signing the Antarctic Treaty in 1983.
                
                ---
                
                ## 2. Evolution of Indian Antarctic Stations
                
                ### Dakshin Gangotri (1983 - 1989)
                Constructed during the 3rd Indian Expedition in an extraordinary 60 days on the floating ice shelf of Queen Maud Land, **Dakshin Gangotri** was India's first permanent base. It housed 12 scientists during its first historic wintering in 1984. By 1989, buried under accumulated snow and ice, it was decommissioned and converted into an automated glaciological benchmark monitoring site.
                
                ### Maitri Station (1989 - Present)
                Recognizing the necessity of solid rock foundations, India constructed **Maitri** in the ice-free rocky oasis of Schirmacher Oasis. Featuring year-round accommodations, clean-air laboratories, and freshwater pumps from the adjacent Lake Priyadarshini, Maitri has served continuously for over 35 years as a bastion for geomagnetic, seismological, and atmospheric investigations.
                
                ### Bharati Station (2012 - Present)
                Inaugurated in 2012 in the Larsemann Hills, East Antarctica, **Bharati** represents the pinnacle of sustainable polar engineering:
                - Constructed from 134 prefabricated shipping containers on stilts to withstand extreme katabatic snow drifts.
                - Equipped with specialized clean rooms, mass spectrometers, LIDAR systems, and high-throughput satellite ground stations that transmit real-time remote sensing data directly to NRSC/ISRO Hyderabad.
                
                ---
                
                ## 3. Expansion to Arctic and the Third Pole
                Building upon its Antarctic expertise, NCPOR expanded its mandate:
                - **2008**: Established **Himadri**, India's Arctic research station at Ny-Ålesund, Svalbard (79°N).
                - **2014**: Deployed **IndARC**, the nation's first moored underwater multi-sensor Arctic observatory.
                - **2016**: Commissioned **Himansh** in the Chandra Basin (4,080 m a.s.l.), Himachal Pradesh, advancing cryospheric glaciology in the High-Mountain Third Pole.
                
                ---
                
                ## 4. The Indian Antarctic Act, 2022
                In 2022, the Parliament of India enacted the historic **Indian Antarctic Act**, providing a robust domestic legal framework governing environmental stewardship, scientific research permits, and strict biosecurity protocols for all Indian expeditions.
                """,
                List.of("History", "Dakshin Gangotri", "Maitri", "Bharati", "Himadri", "Antarctic Treaty"),
                List.of(
                        "India's first Antarctic expedition launched in 1981 under Dr. S.Z. Qasim.",
                        "Dakshin Gangotri was established in 1983 on the ice shelf; Maitri succeeded it in 1989 on bedrock in Schirmacher Oasis.",
                        "Bharati Station (est. 2012) in Larsemann Hills features state-of-the-art containerized stilt architecture and ISRO satellite downlink.",
                        "The Indian Antarctic Act (2022) ensures sovereign environmental governance and biosecurity across all national polar endeavors."
                ),
                List.of("bharati", "maitri", "dakshin-gangotri", "himadri", "himansh"),
                "https://ncpor.res.in/images/knowledge/four-decades-polar.jpg"
        ));

        // 3. Black Carbon Transport to the High Arctic and Cryospheric Amplification
        articleCatalog.put("black-carbon-transport-high-arctic", new KnowledgeArticleResponse(
                "know-003",
                "black-carbon-transport-high-arctic",
                "Black Carbon Transport to the High Arctic and Cryospheric Amplification",
                "Long-range aerosol advection, snow albedo darkening, and positive radiative feedbacks over Svalbard",
                "AEROSOLS_CRYOSPHERE",
                "ARCTIC",
                10,
                "Atmospheric Sciences Group, NCPOR & Himadri Station",
                LocalDate.of(2025, 8, 12),
                "Investigating how refractory black carbon and light-absorbing impurities transported from lower latitudes accelerate Arctic warming and glacial melt in Kongsfjorden through surface albedo decay.",
                """
                # Black Carbon Transport to the High Arctic and Cryospheric Amplification
                
                ## 1. Arctic Amplification and the Aerosol Conundrum
                The Arctic region is warming at nearly four times the global average rate—a phenomenon known as **Arctic Amplification**. While greenhouse gas radiative forcing plays a dominant role, atmospheric aerosols, particularly **black carbon (BC)** and mineral dust, exert outsized regional climate impacts through both atmospheric heating and surface snow albedo reduction.
                
                ---
                
                ## 2. Pathways of Long-Range Transport
                Refractory black carbon particles, emitted from incomplete fossil fuel combustion, biomass burning, and boreal wildfires, are lifted into the mid-troposphere and advected across polar front boundaries:
                1. **Arctic Haze Season**: During winter and early spring, strong surface temperature inversions and stagnant anticyclonic circulation trap advected aerosols in the lower polar troposphere, generating dense regional haze layers.
                2. **Seasonal Scavenging**: As summer approaches, precipitation and fog enhance aerosol wet deposition onto snow and glacial ice surfaces across Svalbard and the Greenland Ice Sheet.
                
                ---
                
                ## 3. The Snow-Albedo Feedback Loop
                When black carbon particles deposit onto pristine snow:
                - Fresh snow typically exhibits a visible albedo of **0.85 to 0.90**.
                - Deposition of merely **10 to 50 parts per billion (ppb)** of black carbon reduces surface albedo by 1 to 5%, absorbing significantly more solar radiation.
                - The absorbed radiation warms the snowpack, inducing grain metamorphism (coarsening snow grains), which further reduces albedo in an accelerating positive feedback loop.
                
                ---
                
                ## 4. In-Situ Monitoring at Himadri Station (Ny-Ålesund)
                Operating from the **Himadri** station at 78°55′N, NCPOR researchers operate continuous:
                - **Multi-wavelength Aethalometers (AE33)** for dual-source (fossil fuel vs. biomass) black carbon apportionment.
                - **Optical Particle Counters** and **Sun Photometers** measuring Aerosol Optical Depth (AOD).
                - Cryoconite and snow sampling on **Midtre Lovénbreen Glacier** to quantify biological and mineral darkening.
                """,
                List.of("Black Carbon", "Arctic Amplification", "Himadri", "AOD", "Albedo", "Ny-Ålesund"),
                List.of(
                        "The Arctic is warming nearly four times faster than the global mean due to Arctic Amplification.",
                        "Long-range advected black carbon deposits on snow, lowering surface albedo from ~0.90 down to 0.80.",
                        "Snow grain coarsening accelerates thermal absorption in a self-reinforcing feedback loop.",
                        "Himadri station maintains continuous aethalometer and AOD measurements at 79°N in Ny-Ålesund."
                ),
                List.of("himadri", "indarc"),
                "https://ncpor.res.in/images/knowledge/black-carbon-arctic.jpg"
        ));

        // 4. Himalayan Cryosphere under a Warming Climate: Observations from Himansh
        articleCatalog.put("himalayan-cryosphere-warming-climate-himansh", new KnowledgeArticleResponse(
                "know-004",
                "himalayan-cryosphere-warming-climate-himansh",
                "Himalayan Cryosphere under a Warming Climate: Observations from Himansh",
                "Decadal glacier mass balance, permafrost active layer monitoring, and hydrological runoff modeling in the Chandra Basin",
                "GLACIOLOGY",
                "HIMALAYA",
                14,
                "Dr. Parmanand Sharma & NCPOR Cryosphere Division",
                LocalDate.of(2025, 7, 05),
                "Comprehensive glaciological observations from India's high-altitude research station Himansh (4,080 m) in the Western Himalayas, documenting glacier retreat, mass balance deficits, and downstream water security.",
                """
                # Himalayan Cryosphere under a Warming Climate: Observations from Himansh
                
                ## 1. The Third Pole and Water Security
                The Hindu Kush Himalaya (HKH) contains the largest concentration of snow and glacier ice outside the polar regions, earning it the designation **"The Third Pole"**. Its glaciers feed ten major Asian river systems, including the Indus, Ganges, and Brahmaputra, providing freshwater security to over 1.9 billion people.
                
                ---
                
                ## 2. Himansh Research Station: High-Altitude Science at 4,080m
                Established by NCPOR in 2016 in the remote Chandra Basin of Lahaul-Spiti, Himachal Pradesh, **Himansh** ("a slice of ice") provides the continuous high-altitude logistics and scientific instrumentation required for rigorous cryospheric monitoring:
                - Elevation: 4,080 meters above sea level.
                - Benchmark Glaciers Monitored: **Sutri Dhaka**, **Batal**, **Samudra Tapu**, **Gepang Gath**, and **Hamtah**.
                - Sensor Network: Automated Weather Stations (AWS) up to 5,800m, ultrasonic snow depth gauges, and runoff gauging flumes.
                
                ---
                
                ## 3. Decadal Glacier Mass Balance Observations
                Direct glaciological mass balance measurements using ablation stake networks and differential GPS benchmark surveys reveal:
                - **Accelerating Negative Mass Balance**: Sutri Dhaka glacier has experienced an average annual geodetic mass loss of **-0.5 to -0.7 meters water equivalent (m w.e.) per year**.
                - **Debris Cover Dynamics**: Supraglacial debris cover thicker than 5-10 cm insulates the underlying ice, whereas thin debris layers (< 2 cm) accelerate surface ablation due to reduced albedo.
                - **Active Layer & Permafrost**: Borehole temperature sensors indicate active-layer thickening in permafrost slopes, raising concerns for high-altitude slope destabilization.
                
                ---
                
                ## 4. GLOF Hazards and Downstream Hydrology
                Accelerating glacial melt has led to the rapid expansion of proglacial and moraine-dammed lakes. NCPOR conducts seasonal bathymetric mapping and satellite SAR interferometry to assess Glacial Lake Outburst Flood (GLOF) vulnerabilities, safeguarding downstream infrastructure and communities across Himachal Pradesh and Ladakh.
                """,
                List.of("Himalaya", "Himansh", "Glacier Mass Balance", "Chandra Basin", "Third Pole", "GLOF"),
                List.of(
                        "The Himalayan cryosphere sustains headwater flows for 1.9 billion people across South Asia.",
                        "Himansh Research Station operates at 4,080m in Lahaul-Spiti, monitoring benchmark glaciers like Sutri Dhaka and Samudra Tapu.",
                        "Glaciers in the Chandra basin exhibit consistent negative mass balance (-0.5 to -0.7 m w.e./yr).",
                        "Continuous GLOF risk assessments and runoff flumes support early warning systems for downstream mountain valleys."
                ),
                List.of("himansh"),
                "https://ncpor.res.in/images/knowledge/himalayan-cryosphere-himansh.jpg"
        ));
    }

    /**
     * Lists educational articles with optional filtering by category, region, and keyword search.
     */
    public List<KnowledgeArticleSummary> getArticles(String category, String region, String search) {
        return articleCatalog.values().stream()
                .filter(article -> {
                    if (category != null && !category.isBlank()) {
                        if (!article.category().equalsIgnoreCase(category.trim())) {
                            return false;
                        }
                    }
                    if (region != null && !region.isBlank()) {
                        if (!article.region().equalsIgnoreCase(region.trim())) {
                            return false;
                        }
                    }
                    if (search != null && !search.isBlank()) {
                        String q = search.trim().toLowerCase(Locale.ROOT);
                        boolean matchesTitle = article.title().toLowerCase(Locale.ROOT).contains(q);
                        boolean matchesSubtitle = article.subtitle().toLowerCase(Locale.ROOT).contains(q);
                        boolean matchesSummary = article.summary().toLowerCase(Locale.ROOT).contains(q);
                        boolean matchesTags = article.tags().stream().anyMatch(t -> t.toLowerCase(Locale.ROOT).contains(q));
                        return matchesTitle || matchesSubtitle || matchesSummary || matchesTags;
                    }
                    return true;
                })
                .map(KnowledgeArticleSummary::fromArticle)
                .toList();
    }

    /**
     * Retrieves full article details by unique ID or slug.
     */
    public KnowledgeArticleResponse getArticleByIdOrSlug(String idOrSlug) {
        if (idOrSlug == null || idOrSlug.isBlank()) {
            throw new NoSuchElementException("Article identifier must not be empty");
        }
        String key = idOrSlug.trim().toLowerCase(Locale.ROOT);

        // Direct slug lookup
        if (articleCatalog.containsKey(key)) {
            return articleCatalog.get(key);
        }

        // Secondary lookup by id
        return articleCatalog.values().stream()
                .filter(a -> a.id().equalsIgnoreCase(idOrSlug.trim()) || a.slug().equalsIgnoreCase(idOrSlug.trim()))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Educational article not found with identifier: " + idOrSlug));
    }
}
