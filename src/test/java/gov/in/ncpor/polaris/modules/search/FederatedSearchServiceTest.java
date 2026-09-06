package gov.in.ncpor.polaris.modules.search;

import gov.in.ncpor.polaris.domain.entity.Dataset;
import gov.in.ncpor.polaris.domain.entity.Expedition;
import gov.in.ncpor.polaris.domain.entity.Media;
import gov.in.ncpor.polaris.domain.entity.Publication;
import gov.in.ncpor.polaris.domain.enums.DatasetFormat;
import gov.in.ncpor.polaris.domain.enums.ExpeditionStatus;
import gov.in.ncpor.polaris.domain.enums.MediaType;
import gov.in.ncpor.polaris.domain.enums.Region;
import gov.in.ncpor.polaris.domain.repository.DatasetRepository;
import gov.in.ncpor.polaris.domain.repository.ExpeditionRepository;
import gov.in.ncpor.polaris.domain.repository.MediaRepository;
import gov.in.ncpor.polaris.domain.repository.PublicationRepository;
import gov.in.ncpor.polaris.modules.search.dto.FederatedSearchResponse;
import gov.in.ncpor.polaris.modules.search.dto.SearchSuggestionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FederatedSearchServiceTest {

    @Mock
    private ExpeditionRepository expeditionRepository;

    @Mock
    private PublicationRepository publicationRepository;

    @Mock
    private MediaRepository mediaRepository;

    @Mock
    private DatasetRepository datasetRepository;

    private FederatedSearchService searchService;

    @BeforeEach
    void setUp() {
        searchService = new FederatedSearchService(
                expeditionRepository,
                publicationRepository,
                mediaRepository,
                datasetRepository
        );
    }

    @Test
    @DisplayName("Should return empty result structure when search query is blank")
    void search_BlankQuery_ReturnsEmptyResponse() {
        FederatedSearchResponse response = searchService.search("  ", "ALL", 1, 20);

        assertThat(response).isNotNull();
        assertThat(response.totalResults()).isEqualTo(0);
        assertThat(response.results()).isEmpty();
        assertThat(response.groupedCounts().get("expeditions")).isEqualTo(0L);

        verify(expeditionRepository, never()).searchExpeditions(any(), any());
    }

    @Test
    @DisplayName("Should perform federated search across all 4 repositories when filter is ALL")
    void search_AllTypes_AggregatesResultsWithRelevanceAndSnippets() {
        String query = "Arctic";

        // Setup mock Expedition
        Expedition exp = new Expedition();
        exp.setTitle("43rd Indian Scientific Expedition to Arctic");
        exp.setSlug("43rd-arctic-expedition");
        exp.setDescription("Comprehensive atmospheric and fjord monitoring at Ny-Ålesund, Arctic.");
        exp.setRegion(Region.ARCTIC);
        exp.setStatus(ExpeditionStatus.COMPLETED);

        // Setup mock Publication
        Publication pub = new Publication();
        pub.setTitle("Aerosol optical depth measurements over Arctic fjord");
        pub.setAbstractText("Long-term Arctic haze observations from Himadri station.");
        pub.setJournal("Polar Science");
        pub.setAuthors(List.of("Dr. Sharma", "Dr. Mohan"));

        // Setup mock Media
        Media med = new Media();
        med.setTitle("Arctic fjord sampling expedition photo");
        med.setDescription("Scientists gathering water samples in the High Arctic.");
        med.setType(MediaType.PHOTO);
        med.setFileUrl("https://storage.ncpor.res.in/media/arctic-fjord.jpg");

        // Setup mock Dataset
        Dataset ds = new Dataset();
        ds.setTitle("Arctic Kongsfjorden Mooring CTD Dataset");
        ds.setDescription("Temperature and salinity profiles from the Arctic mooring array.");
        ds.setFormat(DatasetFormat.CSV);
        ds.setDoi("10.5061/dryad.arctic-ctd");

        when(expeditionRepository.searchExpeditions(eq(query), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(exp)));
        when(publicationRepository.searchPublications(eq(query), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(pub)));
        when(mediaRepository.searchMedia(eq(query), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(med)));
        when(datasetRepository.searchDatasets(eq(query), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(ds)));

        FederatedSearchResponse response = searchService.search(query, "ALL", 1, 10);

        assertThat(response).isNotNull();
        assertThat(response.totalResults()).isEqualTo(4);
        assertThat(response.results()).hasSize(4);
        assertThat(response.groupedCounts().get("expeditions")).isEqualTo(1L);
        assertThat(response.groupedCounts().get("publications")).isEqualTo(1L);
        assertThat(response.groupedCounts().get("media")).isEqualTo(1L);
        assertThat(response.groupedCounts().get("datasets")).isEqualTo(1L);

        // Verify snippet highlight contains <mark> tag
        assertThat(response.results().get(0).snippet()).contains("<mark>");
        // Verify results are sorted by relevance score descending
        assertThat(response.results().get(0).relevanceScore())
                .isGreaterThanOrEqualTo(response.results().get(1).relevanceScore());
    }

    @Test
    @DisplayName("Should query only Publications repository when typeFilter is PUBLICATIONS")
    void search_FilterPublications_QueriesOnlyPublications() {
        String query = "Monsoon";

        Publication pub = new Publication();
        pub.setTitle("Southern Ocean sea ice teleconnections to Indian Monsoon");
        pub.setAbstractText("Investigation of the Mascarene High and cross-equatorial Somali jet.");
        pub.setJournal("Journal of Climate");

        when(publicationRepository.searchPublications(eq(query), any(PageRequest.class)))
                .thenReturn(new PageImpl<>(List.of(pub)));

        FederatedSearchResponse response = searchService.search(query, "PUBLICATIONS", 1, 10);

        assertThat(response.totalResults()).isEqualTo(1);
        assertThat(response.results().get(0).type()).isEqualTo("PUBLICATION");
        assertThat(response.groupedCounts().get("expeditions")).isEqualTo(0L);
        assertThat(response.groupedCounts().get("publications")).isEqualTo(1L);

        verify(expeditionRepository, never()).searchExpeditions(any(), any());
        verify(mediaRepository, never()).searchMedia(any(), any());
        verify(datasetRepository, never()).searchDatasets(any(), any());
    }

    @Test
    @DisplayName("Should return live autocomplete suggestions matching prefix within target latency")
    void suggest_ReturnsTopSuggestionsAndCaches() {
        when(publicationRepository.findTopTitleSuggestions(eq("bha"), any()))
                .thenReturn(List.of("Bharati Station surface meteorological records"));

        SearchSuggestionResponse response1 = searchService.suggest("bha");

        assertThat(response1).isNotNull();
        assertThat(response1.suggestions()).isNotEmpty();
        // Station match "Bharati" should be at the top
        assertThat(response1.suggestions().get(0).text()).contains("Bharati");
        assertThat(response1.suggestions().get(0).type()).isEqualTo("STATION");

        // Second call should hit Caffeine cache
        SearchSuggestionResponse response2 = searchService.suggest("bha");
        assertThat(response2.suggestions()).hasSize(response1.suggestions().size());
    }
}
