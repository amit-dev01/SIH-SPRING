package gov.in.ncpor.polaris.modules.faqs;

import gov.in.ncpor.polaris.modules.faqs.dto.FaqResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FaqsServiceTest {

    private FaqsService faqsService;

    @BeforeEach
    void setUp() {
        faqsService = new FaqsService();
    }

    @Test
    @DisplayName("Should return all FAQs across all categories")
    void getFaqs_ReturnsAllFaqs() {
        List<FaqResponse> faqs = faqsService.getFaqs(null, null);
        assertThat(faqs).hasSize(12);
    }

    @Test
    @DisplayName("Should filter FAQs by specific category")
    void getFaqs_FilterByCategory() {
        List<FaqResponse> permitsFaqs = faqsService.getFaqs("Research Permits", null);
        assertThat(permitsFaqs).hasSize(3);
        assertThat(permitsFaqs).allMatch(f -> f.category().equals("Research Permits"));

        List<FaqResponse> dataPolicyFaqs = faqsService.getFaqs("Open Data Policy", null);
        assertThat(dataPolicyFaqs).hasSize(3);

        List<FaqResponse> logisticsFaqs = faqsService.getFaqs("Polar Logistics", null);
        assertThat(logisticsFaqs).hasSize(3);

        List<FaqResponse> teleconnectionFaqs = faqsService.getFaqs("Climate Teleconnections", null);
        assertThat(teleconnectionFaqs).hasSize(3);
    }

    @Test
    @DisplayName("Should search FAQs by keyword across question, answer, and Hindi question")
    void getFaqs_SearchKeyword() {
        List<FaqResponse> results = faqsService.getFaqs(null, "Somali Jet");
        assertThat(results).hasSize(1);
        assertThat(results.get(0).category()).isEqualTo("Climate Teleconnections");

        List<FaqResponse> droneResults = faqsService.getFaqs(null, "drones");
        assertThat(droneResults).hasSize(1);
        assertThat(droneResults.get(0).question()).contains("UAVs");
    }
}
