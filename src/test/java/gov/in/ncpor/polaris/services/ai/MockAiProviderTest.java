package gov.in.ncpor.polaris.services.ai;

import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MockAiProviderTest {

    private MockAiProvider mockAiProvider;

    @BeforeEach
    void setUp() {
        mockAiProvider = new MockAiProvider();
    }

    @Test
    @DisplayName("Twitter content must be <= 280 characters and contain hashtags")
    void testTwitterContentLengthAndHashtags() {
        String content = mockAiProvider.generateContent(
                "System prompt",
                "Share new findings",
                SocialPlatform.TWITTER,
                "Antarctica Maitri research expedition collecting ice core samples."
        );

        assertNotNull(content);
        assertTrue(content.length() <= 280, "Twitter content must not exceed 280 characters, actual: " + content.length());
        assertTrue(content.contains("#IndiaInAntarctica") || content.contains("#NCPOR"));
        assertTrue(content.contains("https://polaris.ncpor.res.in"));
    }

    @Test
    @DisplayName("Arctic context should generate #Himadri and #ArcticExpedition hashtags")
    void testArcticHashtags() {
        String content = mockAiProvider.generateContent(
                null,
                "Arctic marine study",
                SocialPlatform.LINKEDIN,
                "Himadri research station Svalbard Norway biological observations"
        );

        assertNotNull(content);
        assertTrue(content.contains("#Himadri"));
        assertTrue(content.contains("#NCPOR"));
    }

    @Test
    @DisplayName("Himalayan context should generate #HimalayanGlaciers and #HimanshObservatory")
    void testHimalayanHashtags() {
        String content = mockAiProvider.generateContent(
                null,
                "Glacier mass balance",
                SocialPlatform.FACEBOOK,
                "Himansh research observatory Chandra basin Himalaya glaciological monitoring"
        );

        assertNotNull(content);
        assertTrue(content.contains("#HimalayanGlaciers"));
        assertTrue(content.contains("#ThirdPole") || content.contains("#HimanshObservatory"));
    }

    @Test
    @DisplayName("Instagram content should include atmospheric sub-zero caption")
    void testInstagramContent() {
        String content = mockAiProvider.generateContent(
                null,
                "Field life",
                SocialPlatform.INSTAGRAM,
                "Southern Ocean polar winter"
        );

        assertNotNull(content);
        assertTrue(content.contains("-40°C") || content.contains("silent"));
        assertTrue(content.contains("Polaris"));
    }

    @Test
    @DisplayName("Website content should be formatted as multi-paragraph markdown")
    void testWebsiteMarkdown() {
        String content = mockAiProvider.generateContent(
                null,
                "Full expedition summary",
                SocialPlatform.WEBSITE,
                "Indian Scientific Expedition to Antarctica"
        );

        assertNotNull(content);
        assertTrue(content.startsWith("# "));
        assertTrue(content.contains("NCPOR"));
        assertTrue(content.contains("Open Science"));
    }
}
