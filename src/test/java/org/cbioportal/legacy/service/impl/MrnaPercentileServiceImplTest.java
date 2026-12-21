package org.cbioportal.legacy.service.impl;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import org.cbioportal.legacy.model.MolecularProfile;
import org.cbioportal.legacy.model.MrnaPercentile;
import org.cbioportal.legacy.persistence.MolecularDataRepository;
import org.cbioportal.legacy.service.MolecularProfileService;
import org.cbioportal.legacy.service.exception.MolecularProfileNotFoundException;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class MrnaPercentileServiceImplTest extends BaseServiceImplTest {

  @InjectMocks private MrnaPercentileServiceImpl mrnaPercentileService;

  @Mock private MolecularDataRepository molecularDataRepository;
  @Mock private MolecularProfileService molecularProfileService;

  @Test
  public void fetchMrnaPercentile() throws Exception {
    MrnaPercentile mrnaPercentile1 = new MrnaPercentile();
    mrnaPercentile1.setMolecularProfileId(MOLECULAR_PROFILE_ID);
    mrnaPercentile1.setSampleId("sample_id_2");
    mrnaPercentile1.setEntrezGeneId(ENTREZ_GENE_ID_1);
    mrnaPercentile1.setzScore(new BigDecimal("0.2456"));
    mrnaPercentile1.setPercentile(new BigDecimal("33.333"));

    MrnaPercentile mrnaPercentile2 = new MrnaPercentile();
    mrnaPercentile2.setMolecularProfileId(MOLECULAR_PROFILE_ID);
    mrnaPercentile2.setSampleId("sample_id_2");
    mrnaPercentile2.setEntrezGeneId(2);
    mrnaPercentile2.setzScore(new BigDecimal("0.1456"));
    mrnaPercentile2.setPercentile(new BigDecimal("100"));

    MolecularProfile molecularProfile = new MolecularProfile();
    molecularProfile.setMolecularAlterationType(
        MolecularProfile.MolecularAlterationType.MRNA_EXPRESSION);
    Mockito.when(molecularProfileService.getMolecularProfile(MOLECULAR_PROFILE_ID))
        .thenReturn(molecularProfile);

    List<Integer> entrezGeneIds = List.of(ENTREZ_GENE_ID_1, 2);
    Mockito.when(
            molecularDataRepository.getMrnaPercentilesForSample(
                MOLECULAR_PROFILE_ID, "sample_id_2", entrezGeneIds))
        .thenReturn(List.of(mrnaPercentile1, mrnaPercentile2));

    List<MrnaPercentile> result =
        mrnaPercentileService.fetchMrnaPercentile(
            MOLECULAR_PROFILE_ID, "sample_id_2", entrezGeneIds);

    Assert.assertEquals(2, result.size());
    MrnaPercentile result1 = result.get(0);
    Assert.assertEquals(MOLECULAR_PROFILE_ID, result1.getMolecularProfileId());
    Assert.assertEquals("sample_id_2", result1.getSampleId());
    Assert.assertEquals(ENTREZ_GENE_ID_1, result1.getEntrezGeneId());
    Assert.assertEquals(new BigDecimal("0.2456"), result1.getzScore());
    Assert.assertEquals(new BigDecimal("33.33"), result1.getPercentile());

    MrnaPercentile result2 = result.get(1);
    Assert.assertEquals(MOLECULAR_PROFILE_ID, result2.getMolecularProfileId());
    Assert.assertEquals("sample_id_2", result2.getSampleId());
    Assert.assertEquals((Integer) 2, result2.getEntrezGeneId());
    Assert.assertEquals(new BigDecimal("0.1456"), result2.getzScore());
    Assert.assertEquals(new BigDecimal("100.00"), result2.getPercentile());

    Mockito.verify(molecularDataRepository)
        .getMrnaPercentilesForSample(MOLECULAR_PROFILE_ID, "sample_id_2", entrezGeneIds);
  }

  @Test(expected = MolecularProfileNotFoundException.class)
  public void fetchMrnaPercentileRejectsNonMrnaProfile() throws Exception {
    MolecularProfile molecularProfile = new MolecularProfile();
    molecularProfile.setMolecularAlterationType(
        MolecularProfile.MolecularAlterationType.MUTATION_EXTENDED);
    Mockito.when(molecularProfileService.getMolecularProfile(MOLECULAR_PROFILE_ID))
        .thenReturn(molecularProfile);

    try {
      mrnaPercentileService.fetchMrnaPercentile(
          MOLECULAR_PROFILE_ID, SAMPLE_ID1, List.of(ENTREZ_GENE_ID_1));
    } finally {
      Mockito.verifyNoInteractions(molecularDataRepository);
    }
  }

  @Test
  public void fetchMrnaPercentileReturnsEmptyWhenNoRowsMatch() throws Exception {
    MolecularProfile molecularProfile = new MolecularProfile();
    molecularProfile.setMolecularAlterationType(
        MolecularProfile.MolecularAlterationType.MRNA_EXPRESSION);
    Mockito.when(molecularProfileService.getMolecularProfile(MOLECULAR_PROFILE_ID))
        .thenReturn(molecularProfile);

    List<Integer> entrezGeneIds = List.of(ENTREZ_GENE_ID_1);
    Mockito.when(
            molecularDataRepository.getMrnaPercentilesForSample(
                MOLECULAR_PROFILE_ID, "unknown_sample", entrezGeneIds))
        .thenReturn(Collections.emptyList());

    List<MrnaPercentile> result =
        mrnaPercentileService.fetchMrnaPercentile(
            MOLECULAR_PROFILE_ID, "unknown_sample", entrezGeneIds);

    Assert.assertTrue(result.isEmpty());
  }
}
