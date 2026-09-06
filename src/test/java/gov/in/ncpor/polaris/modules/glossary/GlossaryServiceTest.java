package gov.in.ncpor.polaris.modules.glossary;

import gov.in.ncpor.polaris.modules.glossary.dto.GlossaryTermResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GlossaryServiceTest {

    private GlossaryService glossaryService;

    @BeforeEach
    void setUp() {
        glossaryService = new GlossaryService();
    }

    @Test
    @DisplayName("Should return all cryospheric terms sorted alphabetically")
    void getTerms_ReturnsAlphabeticallySortedList() {
        List<GlossaryTermResponse> terms = glossaryService.getTerms(null, null);
        assertThat(terms).isNotEmpty();
        assertThat(terms.size()).isGreaterThanOrEqualTo(9);

        // Verify alphabetical ordering
        for (int i = 0; i < terms.size() - 1; i++) {
            assertThat(terms.get(i).term().compareToIgnoreCase(terms.get(i + 1).term()))
                    .isLessThanOrEqualTo(0);
        }
    }

    @Test
    @DisplayName("Should verify required terms exist with definitions, Hindi script, and phonetic guides")
    void getTerms_VerifiesRequiredTerms() {
        List<String> requiredTerms = List.of(
                "Albedo", "Cryoconite", "Katabatic Wind",
                "Nunatak", "Calving", "IndARC",
                "Firn Core", "Mass Balance", "Blue Ice"
        );

        for (String termName : requiredTerms) {
            GlossaryTermResponse term = glossaryService.getTerm(termName);
            assertThat(term).isNotNull();
            assertThat(term.definition()).isNotBlank();
            assertThat(term.hindiTranslation()).isNotBlank();
            assertThat(term.hindiScript()).isNotBlank();
            assertThat(term.phoneticGuide()).isNotBlank();
            assertThat(term.relatedStations()).isNotEmpty();
        }
    }

    @Test
    @DisplayName("Should search terms by English and Hindi text")
    void getTerms_SearchFilter() {
        List<GlossaryTermResponse> indarcMatches = glossaryService.getTerms("indarc", null);
        assertThat(indarcMatches).hasSize(1);
        assertThat(indarcMatches.get(0).term()).isEqualTo("IndARC");

        List<GlossaryTermResponse> hindiMatches = glossaryService.getTerms("धवलता", null);
        assertThat(hindiMatches).hasSize(1);
        assertThat(hindiMatches.get(0).term()).isEqualTo("Albedo");
    }

    @Test
    @DisplayName("Should throw NoSuchElementException for non-existent term")
    void getTerm_NotFound() {
        assertThatThrownBy(() -> glossaryService.getTerm("quantum-flux"))
                .isInstanceOf(NoSuchElementException.class);
    }
}
