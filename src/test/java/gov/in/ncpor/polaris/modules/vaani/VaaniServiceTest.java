package gov.in.ncpor.polaris.modules.vaani;

import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import gov.in.ncpor.polaris.modules.vaani.dto.DailyBulletinResponse;
import gov.in.ncpor.polaris.modules.vaani.dto.LanguageResponse;
import gov.in.ncpor.polaris.modules.vaani.dto.SupportedLanguage;
import gov.in.ncpor.polaris.modules.vaani.dto.SynthesizeSpeechResponse;
import gov.in.ncpor.polaris.modules.vaani.dto.TranslateResponse;
import gov.in.ncpor.polaris.services.ai.AiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VaaniServiceTest {

    @Mock
    private AiService aiService;

    private VaaniService vaaniService;

    @BeforeEach
    void setUp() {
        vaaniService = new VaaniService(aiService);
    }

    @Test
    @DisplayName("getSupportedLanguages should return all 9 official and outreach languages")
    void getSupportedLanguages_Returns9Languages() {
        List<LanguageResponse> languages = vaaniService.getSupportedLanguages();

        assertNotNull(languages);
        assertEquals(9, languages.size());

        List<String> codes = languages.stream().map(LanguageResponse::code).toList();
        assertTrue(codes.containsAll(List.of("hi", "ta", "te", "bn", "mr", "kn", "gu", "ml", "en")));

        LanguageResponse hindi = languages.stream()
                .filter(l -> "hi".equals(l.code()))
                .findFirst()
                .orElseThrow();
        assertEquals("Hindi", hindi.name());
        assertEquals("हिन्दी", hindi.nativeName());
        assertEquals("hi-IN", hindi.speechCode());
    }

    @Test
    @DisplayName("translateText should invoke AI service and cache results in Caffeine for subsequent calls")
    void translateText_AiSuccess_AndCaching() {
        String inputText = "Scientists at Bharati Station completed ice core drill operations in Antarctica.";
        String translatedHindi = "भारती स्टेशन के वैज्ञानिकों ने अंटार्कटिका में आइस कोर ड्रिलिंग का काम पूरा किया।";

        when(aiService.generateContent(anyString(), anyString(), eq(SocialPlatform.WEBSITE), eq(inputText)))
                .thenReturn(translatedHindi);

        // First call: Cache miss, invokes AI
        TranslateResponse firstResponse = vaaniService.translateText(inputText, "hi", "en");
        assertNotNull(firstResponse);
        assertEquals(translatedHindi, firstResponse.translatedText());
        assertEquals("hi", firstResponse.targetLang());
        assertEquals("हिन्दी", firstResponse.targetNativeName());
        assertFalse(firstResponse.cached());

        // Second call with same text: Cache hit, does NOT invoke AI again
        TranslateResponse secondResponse = vaaniService.translateText(inputText, "hi", "en");
        assertNotNull(secondResponse);
        assertEquals(translatedHindi, secondResponse.translatedText());
        assertTrue(secondResponse.cached());

        verify(aiService, times(1)).generateContent(anyString(), anyString(), eq(SocialPlatform.WEBSITE), eq(inputText));
    }

    @Test
    @DisplayName("translateText should seamlessly fall back to scientific polar dictionary when AI is unavailable")
    void translateText_DictionaryFallback() {
        String inputText = "National Centre for Polar and Ocean Research operates Bharati Station in Antarctica.";

        when(aiService.generateContent(anyString(), anyString(), eq(SocialPlatform.WEBSITE), eq(inputText)))
                .thenThrow(new RuntimeException("Simulated AI connection timeout"));

        TranslateResponse response = vaaniService.translateText(inputText, "hi", "en");

        assertNotNull(response);
        assertFalse(response.cached());
        // Verify key domain entities were translated into Hindi via the fallback dictionary
        assertTrue(response.translatedText().contains("राष्ट्रीय ध्रुवीय एवं महासागर अनुसंधान केंद्र"));
        assertTrue(response.translatedText().contains("भारती स्टेशन"));
        assertTrue(response.translatedText().contains("अंटार्कटिका"));
    }

    @Test
    @DisplayName("splitIntoSegments should split text exceeding 190 characters into valid sentence segments")
    void splitIntoSegments_SplitsLongTextProperly() {
        String longText = "Namaskar and welcome to Radio Maitri Polar Dispatch from the National Centre for Polar and Ocean Research, Ministry of Earth Sciences. " +
                "At Bharati Station in Larsemann Hills, Antarctica, wintering researchers report a temperature of -22 degrees Celsius with 48-knot blizzard gusts, while atmospheric lidar measurements continue uninterrupted. " +
                "Over at Maitri Station in the Schirmacher Oasis, temperatures hover at -18 degrees Celsius under clear skies as glaciologists monitor lake ice dynamics and calibrate broadband seismometers.";

        List<String> segments = vaaniService.splitIntoSegments(longText, 190);

        assertNotNull(segments);
        assertFalse(segments.isEmpty());
        assertTrue(segments.size() >= 2);

        for (String segment : segments) {
            assertTrue(segment.length() <= 190, "Segment exceeded 190 chars: " + segment.length() + " -> " + segment);
            assertFalse(segment.isBlank());
        }
    }

    @Test
    @DisplayName("synthesizeSpeech should produce valid MP3 audio bytes, base64 data URI, and streaming endpoint URL")
    void synthesizeSpeech_ProducesValidAudioPayload() {
        String text = "Namaskar. Welcome to Radio Maitri Polar Dispatch.";

        SynthesizeSpeechResponse response = vaaniService.synthesizeSpeech(text, "hi", "base64");

        assertNotNull(response);
        assertEquals("hi", response.lang());
        assertEquals("audio/mpeg", response.format());
        assertTrue(response.sizeBytes() > 0);
        assertTrue(response.dataUri().startsWith("data:audio/mp3;base64,"));
        assertTrue(response.audioUrl().contains("/api/v1/vaani/stream?text="));
    }

    @Test
    @DisplayName("getDailyBulletin should generate 60-second Radio Maitri dispatch with station highlights")
    void getDailyBulletin_Success() {
        when(aiService.generateContent(anyString(), anyString(), eq(SocialPlatform.WEBSITE), anyString()))
                .thenReturn("रेडियो मैत्री ध्रुवीय समाचार बुलेटिन: भारती और मैत्री में मौसम स्थिर है।");

        DailyBulletinResponse bulletin = vaaniService.getDailyBulletin("hi");

        assertNotNull(bulletin);
        assertEquals("Radio Maitri Polar Dispatch", bulletin.title());
        assertEquals("hi", bulletin.language());
        assertEquals("हिन्दी", bulletin.nativeLanguage());
        assertNotNull(bulletin.transcript());
        assertNotNull(bulletin.audioUrl());
        assertNotNull(bulletin.audioDataUri());
        assertTrue(bulletin.audioDataUri().startsWith("data:audio/mp3;base64,"));

        // Verify station highlights contain Bharati, Maitri, and Himadri
        assertTrue(bulletin.stationHighlights().containsKey("Bharati"));
        assertTrue(bulletin.stationHighlights().containsKey("Maitri"));
        assertTrue(bulletin.stationHighlights().containsKey("Himadri"));
    }
}
