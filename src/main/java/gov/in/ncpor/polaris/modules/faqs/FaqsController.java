package gov.in.ncpor.polaris.modules.faqs;

import gov.in.ncpor.polaris.modules.faqs.dto.FaqResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/faqs", "/api/faqs"})
@Tag(name = "FAQs Module", description = "Authoritative answers on research permits, open data policy, polar logistics, and climate teleconnections")
public class FaqsController {

    private final FaqsService faqsService;

    public FaqsController(FaqsService faqsService) {
        this.faqsService = faqsService;
    }

    @GetMapping
    @Operation(summary = "List frequently asked questions with category and keyword search filters")
    public ResponseEntity<List<FaqResponse>> getFaqs(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search
    ) {
        List<FaqResponse> faqs = faqsService.getFaqs(category, search);
        return ResponseEntity.ok(faqs);
    }
}
