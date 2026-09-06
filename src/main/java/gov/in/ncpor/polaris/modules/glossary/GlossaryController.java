package gov.in.ncpor.polaris.modules.glossary;

import gov.in.ncpor.polaris.modules.glossary.dto.GlossaryTermResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/glossary", "/api/glossary"})
@Tag(name = "Glossary Module", description = "Cryospheric and polar science terms, definitions, Hindi translations, and phonetic guides")
public class GlossaryController {

    private final GlossaryService glossaryService;

    public GlossaryController(GlossaryService glossaryService) {
        this.glossaryService = glossaryService;
    }

    @GetMapping
    @Operation(summary = "List cryospheric glossary terms sorted alphabetically with optional search and category filters")
    public ResponseEntity<List<GlossaryTermResponse>> getTerms(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category
    ) {
        List<GlossaryTermResponse> terms = glossaryService.getTerms(search, category);
        return ResponseEntity.ok(terms);
    }

    @GetMapping("/{term}")
    @Operation(summary = "Retrieve term definition, phonetic guide, and related datasets by term name or slug")
    public ResponseEntity<GlossaryTermResponse> getTerm(@PathVariable String term) {
        GlossaryTermResponse termResponse = glossaryService.getTerm(term);
        return ResponseEntity.ok(termResponse);
    }
}
