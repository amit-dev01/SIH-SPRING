package gov.in.ncpor.polaris.services.ai;

import gov.in.ncpor.polaris.domain.enums.SocialPlatform;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiServiceManagerTest {

    @Mock
    private GroqAiProvider groqAiProvider;

    @Mock
    private GeminiAiProvider geminiAiProvider;

    @Mock
    private OllamaAiProvider ollamaAiProvider;

    private MockAiProvider mockAiProvider;
    private AiProperties aiProperties;
    private AiServiceManager aiServiceManager;

    @BeforeEach
    void setUp() {
        mockAiProvider = new MockAiProvider();
        aiProperties = new AiProperties();
        aiProperties.setProvider("groq");

        aiServiceManager = new AiServiceManager(
                aiProperties,
                groqAiProvider,
                geminiAiProvider,
                ollamaAiProvider,
                mockAiProvider
        );
    }

    @Test
    @DisplayName("Should use primary provider when it succeeds")
    void testPrimaryProviderSuccess() {
        when(groqAiProvider.isAvailable()).thenReturn(true);
        when(groqAiProvider.getProviderName()).thenReturn("groq");
        when(groqAiProvider.generateContent(any(), any(), any(), any()))
                .thenReturn("Groq generated polar update");

        String result = aiServiceManager.generateContent("sys", "usr", SocialPlatform.TWITTER, "context");

        assertEquals("Groq generated polar update", result);
        verify(groqAiProvider, times(1)).generateContent(any(), any(), any(), any());
        verifyNoInteractions(geminiAiProvider);
        verifyNoInteractions(ollamaAiProvider);
    }

    @Test
    @DisplayName("Should automatically failover through Gemini when Groq fails")
    void testFailoverToGemini() {
        when(groqAiProvider.isAvailable()).thenReturn(true);
        when(groqAiProvider.getProviderName()).thenReturn("groq");
        when(groqAiProvider.generateContent(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Groq 429 Rate Limit Exceeded"));

        when(geminiAiProvider.isAvailable()).thenReturn(true);
        when(geminiAiProvider.generateContent(any(), any(), any(), any()))
                .thenReturn("Gemini generated polar update");

        String result = aiServiceManager.generateContent("sys", "usr", SocialPlatform.LINKEDIN, "context");

        assertEquals("Gemini generated polar update", result);
        verify(groqAiProvider, times(1)).generateContent(any(), any(), any(), any());
        verify(geminiAiProvider, times(1)).generateContent(any(), any(), any(), any());
    }

    @Test
    @DisplayName("Should fall back to MockAiProvider and NEVER throw 500 when all live providers fail")
    void testFailoverToMockWhenAllFail() {
        when(groqAiProvider.isAvailable()).thenReturn(true);
        when(groqAiProvider.getProviderName()).thenReturn("groq");
        when(groqAiProvider.generateContent(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Groq network timeout"));

        when(geminiAiProvider.isAvailable()).thenReturn(true);
        when(geminiAiProvider.generateContent(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Gemini quota exhausted"));

        when(ollamaAiProvider.isAvailable()).thenReturn(true);
        when(ollamaAiProvider.generateContent(any(), any(), any(), any()))
                .thenThrow(new RuntimeException("Ollama daemon unreachable"));

        String result = aiServiceManager.generateContent("sys", "usr", SocialPlatform.TWITTER, "Antarctica ice shelves");

        assertNotNull(result);
        assertFalse(result.isBlank());
        assertTrue(result.contains("#IndiaInAntarctica") || result.contains("#NCPOR"));
    }
}
