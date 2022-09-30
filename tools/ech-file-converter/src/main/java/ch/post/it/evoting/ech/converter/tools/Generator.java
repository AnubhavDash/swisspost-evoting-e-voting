/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ElectionImport;
import ch.post.it.evoting.tools.commons.utils.JsonFileUtils;
import ch.post.it.evoting.tools.commons.utils.XmlFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.SignerP7;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierP7;

/**
 * The type Generator.
 */
public class Generator {


    private final XmlFileUtils xmlFileUtils = new XmlFileUtils();

    private final JsonFileUtils jsonFileUtils = new JsonFileUtils();

    private final SignerP7 signerP7 = new SignerP7();

    private final VerifierP7 verifierP7 = new VerifierP7();

    /**
     * Generate election import file.
     */
    public void generateElectionImport(final String eVotingConfigPath, final String jsonPath, boolean electoralAuthorities,
                                       final String p12Path, final char[] p12Password, final String caPath,
                                       final boolean verifySign, final boolean sign) {
        if (jsonPath != null && !jsonPath.isEmpty()) {

            if (!eVotingConfigPath.isEmpty() && xmlFileUtils.validateFile(eVotingConfigPath)) {

                try {
                    if (verifySign) {
                        verifierP7.verifyP7Signature(eVotingConfigPath, caPath);
                    }

                    Configuration eVotingConfig = xmlFileUtils
                            .parseXML(eVotingConfigPath, xmlFileUtils.getSchema(Constants.E_VOTING_CONFIG_XSD), Configuration.class);

                    // Election Import
                    ElectionImportBuilder builder = new ElectionImportBuilder();
                    ElectionImport electionImport = builder.buildElectionImport(eVotingConfig, electoralAuthorities);

                    jsonFileUtils.writeToFile(electionImport, jsonPath);

                    if (sign) {
                        signerP7.signFileP7(p12Path, p12Password, jsonPath, caPath);
                    }

                    LogHelper.log(LogAction.ELECTION_IMPORT_OK, jsonPath + " file generated correctly", LogSeverity.INFO);

                } catch (BaseException e) {
                    LogHelper.log(LogAction.ELECTION_IMPORT_KO, e, LogSeverity.ERROR);
                }
            } else {
                LogHelper.log(LogAction.ELECTION_IMPORT_KO, "Input file configuration-anonymized.xml missing", LogSeverity.ERROR);
            }
        } else {
            LogHelper.log(LogAction.ELECTION_IMPORT_KO, "Output path jsonPath is empty", LogSeverity.ERROR);
        }
    }
}
