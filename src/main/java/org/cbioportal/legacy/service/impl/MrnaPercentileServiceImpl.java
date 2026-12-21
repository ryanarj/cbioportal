package org.cbioportal.legacy.service.impl;

import java.math.RoundingMode;
import java.util.List;
import org.cbioportal.legacy.model.MolecularProfile;
import org.cbioportal.legacy.model.MrnaPercentile;
import org.cbioportal.legacy.persistence.MolecularDataRepository;
import org.cbioportal.legacy.service.MolecularProfileService;
import org.cbioportal.legacy.service.MrnaPercentileService;
import org.cbioportal.legacy.service.exception.MolecularProfileNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MrnaPercentileServiceImpl implements MrnaPercentileService {

  @Autowired private MolecularDataRepository molecularDataRepository;
  @Autowired private MolecularProfileService molecularProfileService;

  @Override
  public List<MrnaPercentile> fetchMrnaPercentile(
      String molecularProfileId, String sampleId, List<Integer> entrezGeneIds)
      throws MolecularProfileNotFoundException {

    validateMolecularProfile(molecularProfileId);

    List<MrnaPercentile> mrnaPercentileList =
        molecularDataRepository.getMrnaPercentilesForSample(
            molecularProfileId, sampleId, entrezGeneIds);

    for (MrnaPercentile mrnaPercentile : mrnaPercentileList) {
      if (mrnaPercentile.getPercentile() != null) {
        mrnaPercentile.setPercentile(
            mrnaPercentile.getPercentile().setScale(2, RoundingMode.HALF_UP));
      }
    }

    return mrnaPercentileList;
  }

  private void validateMolecularProfile(String molecularProfileId)
      throws MolecularProfileNotFoundException {

    MolecularProfile molecularProfile =
        molecularProfileService.getMolecularProfile(molecularProfileId);

    if (!molecularProfile
        .getMolecularAlterationType()
        .equals(MolecularProfile.MolecularAlterationType.MRNA_EXPRESSION)) {

      throw new MolecularProfileNotFoundException(molecularProfileId);
    }
  }
}
