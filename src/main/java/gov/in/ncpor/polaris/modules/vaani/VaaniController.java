package gov.in.ncpor.polaris.modules.vaani;

import gov.in.ncpor.polaris.common.ApiResponse;
import gov.in.ncpor.polaris.modules.vaani.dto.DailyBulletinResponse;
import gov.in.ncpor.polaris.modules.vaani.dto.LanguageResponse;
import gov.in.ncpor.polaris.modules.vaani.dto.SupportedLanguage;
import gov.in.ncpor.polaris.modules.vaani.dto.SynthesizeSpeechRequest;
import gov.in.ncpor.polaris.modules.vaani.dto.SynthesizeSpeechResponse;
import gov.in.ncpor.polaris.modules.vaani.dto.TranslateRequest;
import gov.in.ncpor.polaris.modules.vaani.dto.TranslateResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

/**
 * REST Controller for Vaani Multilingual Localization and Speech Synthesis.
 * Dual-mounted on /api/v1/vaani and /api/vaani.
 */
@RestController
@RequestMapping({"/api/v1/vaani", "/api/vaani"})
@Tag(name = "Vaani", description = "Endpoints for AI-powered multilingual translation, speech synthesis, and Radio Maitri bulletins")
public class VaaniController {

    private final VaaniService vaaniService;

    public VaaniController(VaaniService vaaniService) {
        this.vaaniService = vaaniService;
    }

    /**
     * GET /languages - Metadata of all 9 supported languages
     */
    @GetMapping("/languages")
    @Operation(summary = "List all supported languages with native names and speech synthesis codes")
    public ResponseEntity<ApiResponse<List<LanguageResponse>>> getLanguages() {
        List<LanguageResponse> languages = vaaniService.getSupportedLanguages();
        return ResponseEntity.ok(ApiResponse.success(languages, "Supported languages retrieved successfully"));
    }

    /**
     * POST /translate - Translate scientific text between supported languages
     */
    @PostMapping("/translate")
    @Operation(summary = "Translate text into an Indian language or English using AI and domain dictionaries")
    public ResponseEntity<ApiResponse<TranslateResponse>> translate(@Valid @RequestBody TranslateRequest request) {
        TranslateResponse response = vaaniService.translateText(
                request.text(),
                request.targetLang(),
                request.sourceLang()
        );
        return ResponseEntity.ok(ApiResponse.success(response, "Text translated successfully"));
    }

    /**
     * POST /synthesize - Synthesize text into spoken MP3 audio / base64 data URI
     */
    @PostMapping("/synthesize")
    @Operation(summary = "Synthesize spoken audio from text in any supported language")
    public ResponseEntity<ApiResponse<SynthesizeSpeechResponse>> synthesize(@Valid @RequestBody SynthesizeSpeechRequest request) {
        SynthesizeSpeechResponse response = vaaniService.synthesizeSpeech(
                request.text(),
                request.lang(),
                request.format()
        );
        return ResponseEntity.ok(ApiResponse.success(response, "Speech synthesized successfully"));
    }

    /**
     * GET /stream - Direct audio/mpeg streaming endpoint
     */
    @GetMapping(value = "/stream", produces = "audio/mpeg")
    @Operation(summary = "Stream binary MP3 audio directly for web and media players")
    public ResponseEntity<byte[]> streamAudio(
            @RequestParam String text,
            @RequestParam(defaultValue = "hi") String lang
    ) {
        SupportedLanguage language = SupportedLanguage.fromCodeOrDefault(lang, SupportedLanguage.HI);
        byte[] audioBytes = vaaniService.synthesizeSpeechBytes(text, language);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_TYPE, "audio/mpeg")
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"polar-speech-" + language.getCode() + ".mp3\"")
                .cacheControl(CacheControl.maxAge(Duration.ofHours(1)))
                .body(audioBytes);
    }

    /**
     * GET /daily-bulletin - 60-second "Radio Maitri Polar Dispatch" in requested language
     */
    @GetMapping("/daily-bulletin")
    @Operation(summary = "Get the daily 60-second Radio Maitri Polar Dispatch with transcript and audio link")
    public ResponseEntity<ApiResponse<DailyBulletinResponse>> getDailyBulletin(
            @RequestParam(defaultValue = "hi") String lang
    ) {
        DailyBulletinResponse bulletin = vaaniService.getDailyBulletin(lang);
        return ResponseEntity.ok(ApiResponse.success(bulletin, "Daily polar dispatch bulletin retrieved successfully"));
    }
}
