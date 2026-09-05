package gov.in.ncpor.polaris.services.ai;

import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic, zero-dependency AI content provider.
 * Guarantees high-fidelity generation for offline demonstrations, testing, and ultimate failover.
 */
@Component("mockAiProvider")
public class MockAiProvider implements AiService {

    private static final Logger log = LoggerFactory.getLogger(MockAiProvider.class);

    @Override
    public String getProviderName() {
        return "mock";
    }

    @Override
    public String generateContent(String systemPrompt, String userPrompt, SocialPlatform platform, String sourceContent) {
        log.info("Generating deterministic content via MockAiProvider for platform: {}", platform);

        String context = (sourceContent != null ? sourceContent : "") + " " + (userPrompt != null ? userPrompt : "");
        String contextLower = context.toLowerCase();

        // 1. Keyword analysis
        List<String> hashtags = new ArrayList<>();
        String regionTopic;

        if (contextLower.contains("antarctica") || contextLower.contains("maitri") || contextLower.contains("bharati")) {
            hashtags.add("#IndiaInAntarctica");
            hashtags.add("#MaitriStation");
            hashtags.add("#BharatiStation");
            regionTopic = "Antarctic Ice Dynamics & Atmospheric Research";
        } else if (contextLower.contains("arctic") || contextLower.contains("himadri") || contextLower.contains("svalbard") || contextLower.contains("ny-alesund")) {
            hashtags.add("#Himadri");
            hashtags.add("#ArcticExpedition");
            hashtags.add("#SvalbardScience");
            regionTopic = "Arctic Marine & Terrestrial Ecosystems";
        } else if (contextLower.contains("himalaya") || contextLower.contains("himansh") || contextLower.contains("spiti") || contextLower.contains("glacier")) {
            hashtags.add("#HimalayanGlaciers");
            hashtags.add("#HimanshObservatory");
            hashtags.add("#ThirdPole");
            regionTopic = "Himalayan Cryosphere & Glaciological Monitoring";
        } else {
            hashtags.add("#PolarScience");
            hashtags.add("#IndiaPolarMission");
            hashtags.add("#MoES");
            regionTopic = "Polar & Ocean Science Outreach";
        }

        hashtags.add("#NCPOR");
        String tagsJoined = String.join(" ", hashtags);

        // 2. Platform tailoring
        SocialPlatform targetPlatform = platform != null ? platform : SocialPlatform.WEBSITE;

        return switch (targetPlatform) {
            case TWITTER -> buildTwitterPost(regionTopic, tagsJoined);
            case FACEBOOK -> buildFacebookPost(regionTopic, tagsJoined, context);
            case INSTAGRAM -> buildInstagramPost(regionTopic, tagsJoined);
            case LINKEDIN -> buildLinkedInPost(regionTopic, tagsJoined);
            case WEBSITE -> buildWebsiteMarkdown(regionTopic, tagsJoined, context);
        };
    }

    private String buildTwitterPost(String topic, String hashtags) {
        String base = String.format("❄️ Scientific Update from @NCPOR_Goa: Groundbreaking observations on %s highlight crucial climate dynamics at Earth's frontiers. Discover research datasets & field updates: https://polaris.ncpor.res.in %s",
                topic, hashtags);

        // Strictly ensure <= 280 characters for Twitter/X
        if (base.length() > 280) {
            String truncated = String.format("❄️ @NCPOR_Goa: New insights on %s at Earth's frontiers. Explore data: https://polaris.ncpor.res.in %s",
                    topic, hashtags);
            if (truncated.length() > 280) {
                return truncated.substring(0, 277) + "...";
            }
            return truncated;
        }
        return base;
    }

    private String buildFacebookPost(String topic, String hashtags, String context) {
        return String.format("""
                🧊 Exploring Our Planet's Extremes: %s
                
                The National Centre for Polar and Ocean Research (NCPOR), Ministry of Earth Sciences, continues to advance our understanding of polar science. Our scientists endure extreme polar conditions to collect vital cryospheric and atmospheric data that shapes global climate models.
                
                From tracking shifting ice shelves to analyzing long-term meteorological shifts, these ongoing missions provide vital insights for climate resilience across the Indian subcontinent and the globe.
                
                🔗 Dive into expeditions, high-resolution media galleries, and open datasets on the Polaris Portal:
                https://polaris.ncpor.res.in
                
                %s #ScienceOutreach #IndiaPolarScience
                """, topic, hashtags);
    }

    private String buildInstagramPost(String topic, String hashtags) {
        return String.format("""
                Life at -40°C: Where science meets the ultimate horizon ❄️🇦🇶
                
                Behind every dataset lies weeks of enduring whiteouts, sub-zero winds, and relentless polar nights. Our researchers at NCPOR stations stand guard at Earth's cryospheric boundaries, unearthing secrets locked in ancient ice cores and polar waters.
                
                "In the silence of the ice, we find the clearest answers to our planet's future."
                
                📍 Location: Polar Research Field Station
                🔭 Focus: %s
                
                Swipe through our latest field captures on the Polaris portal. Link in bio!
                
                .
                .
                .
                %s #ExtremeScience #LifeAtThePoles #FieldWork #AtmosphericScience #Glaciology
                """, topic, hashtags);
    }

    private String buildLinkedInPost(String topic, String hashtags) {
        return String.format("""
                Strengthening India's Polar & Ocean Science Leadership: Insights on %s
                
                The National Centre for Polar and Ocean Research (NCPOR), under the Ministry of Earth Sciences (MoES), announces significant progress across ongoing polar observation campaigns.
                
                Key Highlights:
                • High-precision longitudinal data collection across polar and high-altitude Himalayan monitoring stations.
                • Interdisciplinary collaboration analyzing air-sea-ice interactions and cryospheric mass balances.
                • Democratization of research through open-access scientific datasets compliant with international polar data standards.
                
                These findings are integral to national climate action plans and global environmental policy frameworks.
                
                Access full research papers, expedition reports, and geospatial data: https://polaris.ncpor.res.in
                
                %s #PolarResearch #ClimatePolicy #EarthSciences #ScientificCollaboration
                """, topic, hashtags);
    }

    private String buildWebsiteMarkdown(String topic, String hashtags, String context) {
        return String.format("""
                # %s: Research Overview & Expedition Insights
                
                The National Centre for Polar and Ocean Research (NCPOR) has published comprehensive observations and field datasets reflecting recent investigations across Earth's polar realms. Through rigorous on-site measurements and cutting-edge remote sensing, these missions examine the compounding effects of global atmospheric and oceanic shifts on sensitive cryospheric ecosystems.
                
                Field personnel stationed across research bases maintain continuous monitoring of ice sheet mass balance, atmospheric chemistry, and marine biodiversity. The synthesis of this primary empirical data enables researchers worldwide to enhance predictive climate modeling and address urgent questions regarding sea-level rise and regional weather patterns.
                
                All corresponding data records, peer-reviewed publications, and high-definition expedition media are cataloged within the Polaris Science Outreach Portal. Researchers and academic institutions are encouraged to access these resources in accordance with Open Science principles.
                
                *Keywords: %s*
                """, topic, hashtags);
    }
}
