/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.tools;

import java.io.File;
import java.nio.file.Paths;
import java.util.List;

import ch.post.it.evoting.ech.converter.constants.ConverterConstants;
import ch.post.it.evoting.ech.converter.model.output.ElectionEventAliasToIdCsvRow;
import ch.post.it.evoting.ech.converter.model.output.SIVDecryptionCSVRow;
import ch.post.it.evoting.ech.converter.model.output.SIVOutputCSVRow;
import ch.post.it.evoting.ech.converter.model.output.SVVOutputCSVRow;
import ch.post.it.evoting.ech.converter.model.output.VotingCardsCSVRow;
import ch.post.it.evoting.tools.commons.constants.Constants;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.integration.csv.VotingCardAliasToIdCSVRow;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.DataConfig;
import ch.post.it.evoting.tools.commons.model.integration.dataConfig.builders.DataConfigBuilder;
import ch.post.it.evoting.tools.commons.model.integration.electionExport.ElectionExport;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.ElectionImport;
import ch.post.it.evoting.tools.commons.model.integration.sdf.Results;
import ch.post.it.evoting.tools.commons.utils.CsvFileUtils;
import ch.post.it.evoting.tools.commons.utils.JsonFileUtils;
import ch.post.it.evoting.tools.commons.utils.XmlFileUtils;
import ch.post.it.evoting.tools.commons.utils.signature.SignerMetadata;
import ch.post.it.evoting.tools.commons.utils.signature.SignerP7;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierMetadata;
import ch.post.it.evoting.tools.commons.utils.signature.VerifierP7;

/**
 * The type Generator.
 */
public class Generator {

	private static final String COMMA_DELIMITER = ",";

	private final XmlFileUtils xmlFileUtils = new XmlFileUtils();

	private final DataConfigBuilder dataConfigBuilder = new DataConfigBuilder();

	private final VotingCardBuilder vcaBuilder = new VotingCardBuilder();

	private final JsonFileUtils jsonFileUtils = new JsonFileUtils();

	private final SignerMetadata signer = new SignerMetadata();

	private final VerifierMetadata verifierMd = new VerifierMetadata();

	private final SignerP7 signerP7 = new SignerP7();

	private final VerifierP7 verifierP7 = new VerifierP7();

	/**
	 * Generate election import file.
	 *
	 * @param eVotingConfigPath
	 * @param jsonPath
	 * @param electoralAuthorities
	 * @param dataConfigPath
	 * @param vcaPath
	 * @param p12Path
	 * @param p12Password
	 * @param caPath
	 * @param verifySign
	 * @param sign
	 */
	public void generateElectionImport(final String eVotingConfigPath, final String jsonPath, boolean electoralAuthorities,
			final String dataConfigPath, final String vcaPath, final String p12Path, final char[] p12Password, final String caPath,
			final boolean verifySign, final boolean sign) {
		if (jsonPath != null && !jsonPath.isEmpty() && dataConfigPath != null && !dataConfigPath.isEmpty()) {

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

					// Data config
					DataConfig dc = dataConfigBuilder.build(electionImport);

					jsonFileUtils.writeToFile(dc, dataConfigPath);

					if (sign) {
						signerP7.signFileP7(p12Path, p12Password, dataConfigPath, caPath);
					}

					LogHelper.log(LogAction.DATA_CONFIG_OK, dataConfigPath + " file generated correctly", LogSeverity.INFO);

					// Voting card alias
					List<VotingCardsCSVRow> vca = vcaBuilder.buildVotingCardsAlias(eVotingConfig);

					CsvFileUtils.writeCsvFile(vca, vcaPath, COMMA_DELIMITER);
					if (sign) {
						signerP7.signFileP7(p12Path, p12Password, vcaPath, caPath);
					}

					LogHelper.log(LogAction.VOTING_CARD_ALIAS_OK, vcaPath + " file generated correctly", LogSeverity.INFO);

				} catch (BaseException e) {
					LogHelper.log(LogAction.ELECTION_IMPORT_KO, e, LogSeverity.ERROR);
				}
			} else {
				LogHelper.log(LogAction.ELECTION_IMPORT_KO, "Input file configuration-anonymized.xml missing", LogSeverity.ERROR);
			}
		} else {
			LogHelper.log(LogAction.ELECTION_IMPORT_KO, "Output paths (jsonPath and/or dataConfigPath) are empty", LogSeverity.ERROR);
		}
	}

	/**
	 * Generate svv file.
	 *
	 * @param votingCardAliasToIdPath
	 * @param ballotsSourcePath
	 * @param svvFileName
	 * @param svvPath
	 * @param privateKey
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param abCaChainPath
	 * @param ballotBoxFilename
	 * @param electionInformationContentPath
	 * @param verifySign
	 * @param sign
	 */
	public void generateSVV(final String votingCardAliasToIdPath, final String ballotsSourcePath, final String svvFileName, final String svvPath,
			String privateKey, final String csrPath, final String electionExportPath, final String electionEventId, final List<String> abCaChainPath,
			final String ballotBoxFilename, final String electionInformationContentPath, final boolean verifySign, final boolean sign) {

		try {
			// Verify voting_card_alias_to_id file
			if (verifySign) {
				LogHelper.log(LogAction.APP, "Verify signature of files", LogSeverity.DEBUG);
				verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, electionEventId, abCaChainPath, votingCardAliasToIdPath);
			}

			List<SVVOutputCSVRow> rows = SVVBuilder
					.buildSVVOutputCSVRows(votingCardAliasToIdPath, ballotsSourcePath, svvFileName, csrPath, electionExportPath, electionEventId,
							ballotBoxFilename, electionInformationContentPath, abCaChainPath, verifySign);

			CsvFileUtils.writeCsvFile(rows, svvPath, null);

			if (sign) {
				signer.signFile(privateKey, svvPath);
			}

			LogHelper.log(LogAction.SVV_OK, svvPath + " file generated correctly", ErrorCode.SUCCESS, LogSeverity.INFO);
		} catch (BaseException e) {
			LogHelper.log(LogAction.SVV_KO, e, e.getErrorCode(), LogSeverity.ERROR);
		}
	}

	/**
	 * Generate siv file.
	 *
	 * @param votingCardAliasToIdPath
	 * @param ballotsSourcePath
	 * @param sivFileName
	 * @param sivPath
	 * @param privateKey
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param abCaChainPath
	 * @param ballotBoxFilename
	 * @param electionInformationContentPath
	 * @param verifySign
	 * @param sign
	 */
	public void generateSIV(final String votingCardAliasToIdPath, final String ballotsSourcePath, final String sivFileName, final String sivPath,
			String privateKey, final String csrPath, final String electionExportPath, final String electionEventId, final List<String> abCaChainPath,
			final String ballotBoxFilename, final String electionInformationContentPath, final boolean verifySign, boolean sign) {

		try {
			// Verify voting_card_alias_to_id file
			if (verifySign) {
				LogHelper.log(LogAction.APP, "Verify signature of files", LogSeverity.DEBUG);
				verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, electionEventId, abCaChainPath, votingCardAliasToIdPath);
			}

			List<SIVOutputCSVRow> rows = SIVBuilder
					.buildSIVOutputCSVRows(votingCardAliasToIdPath, ballotsSourcePath, sivFileName, csrPath, electionExportPath, electionEventId,
							ballotBoxFilename, electionInformationContentPath, abCaChainPath, verifySign);

			CsvFileUtils.writeCsvFile(rows, sivPath, null);

			if (sign) {
				signer.signFile(privateKey, sivPath);
			}

			LogHelper.log(LogAction.SIV_OK, sivPath + " file generated correctly", ErrorCode.SUCCESS, LogSeverity.INFO);
		} catch (BaseException e) {
			LogHelper.log(LogAction.SIV_KO, e, e.getErrorCode(), LogSeverity.ERROR);
		}
	}

	/**
	 * Generate siv from decryption file.
	 *
	 * @param ballotsSourcePath
	 * @param decryptionFileNamePrefix
	 * @param sivPath
	 * @param privateKey
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param abCaChainPath
	 * @param verifySign
	 */
	public void generateSIVFromDecryption(final String ballotsSourcePath, final String decryptionFileNamePrefix, final String sivPath,
			final String privateKey, final String csrPath, final String electionExportPath, final String electionEventId,
			final List<String> abCaChainPath, final boolean verifySign, final boolean sign) {

		try {
			List<SIVDecryptionCSVRow> sivRows = SIVFromDecryptionBuilder
					.buildSIVDecryptionCsvRows(ballotsSourcePath, decryptionFileNamePrefix, csrPath, electionExportPath, electionEventId,
							abCaChainPath, verifySign);

			CsvFileUtils.writeCsvFile(sivRows, sivPath, null);
			if (sign) {
				signer.signFile(privateKey, sivPath);
			}

			LogHelper.log(LogAction.SIV_FROM_DECRYPTION_OK, sivPath + " file generated correctly", ErrorCode.SUCCESS, LogSeverity.INFO);
		} catch (BaseException e) {
			LogHelper.log(LogAction.SIV_FROM_DECRYPTION_KO, e, e.getErrorCode(), LogSeverity.ERROR);
		}
	}

	/**
	 * Generate decrypt file.
	 *
	 * @param ballotsPath
	 * @param decryptedOutputFileName
	 * @param dataConfigPath
	 * @param sdfPath
	 * @param privateKey
	 * @param abCaChainPath
	 * @param csrPath
	 * @param electionExportPath
	 * @param electionEventId
	 * @param verifySign
	 * @param sign
	 */
	public void generateSDF(final String ballotsPath, final String decryptedOutputFileName, final String dataConfigPath, final String sdfPath,
			final String privateKey, final List<String> abCaChainPath, final String csrPath, final String electionExportPath,
			final String electionEventId, final boolean verifySign, final boolean sign) {

		try {

			if (verifySign) {
				LogHelper.log(LogAction.APP, "Verify signature of files", LogSeverity.DEBUG);
				verifierMd.verifySignatureOfFiles(electionExportPath, csrPath, electionEventId, abCaChainPath, dataConfigPath);
			}

			if (jsonFileUtils.validateFile(dataConfigPath)) {

				File dataConfigFile = new File(dataConfigPath);
				DataConfig dataConfig = jsonFileUtils.readFromFile(Paths.get(dataConfigFile.getPath()), DataConfig.class);

				DecryptFileBuilder decryptBuilder = new DecryptFileBuilder();
				Results result = decryptBuilder
						.buildDecryptFile(ballotsPath, decryptedOutputFileName, dataConfig, csrPath, electionExportPath, electionEventId,
								abCaChainPath, verifySign);

				if (sdfPath.lastIndexOf(ConverterConstants.XML_FILE_EXTENSION) > -1) {
					// Create file
					XmlFileUtils.writeXMLToFile(result, xmlFileUtils.getSchema(Constants.E_VOTING_DECRYPT_XSD), sdfPath, Results.class);
					if (sign) {
						signerP7.signFileP7(sdfPath, privateKey, abCaChainPath, csrPath, electionExportPath, electionEventId);
					}

					LogHelper.log(LogAction.SDF_OK, sdfPath + " file generated correctly", ErrorCode.SUCCESS, LogSeverity.INFO);
				} else {
					LogHelper.log(LogAction.SDF_KO, "Invalid extension of sdf file output", ErrorCode.FILE_NOT_FOUND, LogSeverity.ERROR);
				}

			} else {
				LogHelper.log(LogAction.SDF_KO, "Data Config file does not exist", ErrorCode.FILE_NOT_FOUND, LogSeverity.ERROR);
			}

		} catch (BaseException e) {
			LogHelper.log(LogAction.SDF_KO, e, e.getErrorCode(), LogSeverity.ERROR);
		}
	}

	/**
	 * Generate election event alias to id file.
	 *
	 * @param electionExportPath
	 * @param electionEventAliasToIdPath
	 * @param privateKey
	 * @param sign
	 */
	public void generateElectionEventAliasToId(final String electionExportPath, final String electionEventAliasToIdPath, final String privateKey,
			final boolean sign) {

		if (jsonFileUtils.validateFile(electionExportPath)) {

			File electionExportFile = new File(electionExportPath);

			try {
				ElectionExport electionExport = jsonFileUtils.readFromFile(Paths.get(electionExportFile.getPath()), ElectionExport.class);
				List<ElectionEventAliasToIdCsvRow> rows = ElectionEventAliasToIdBuilder.buildElectionEventAliasToIdCsvRows(electionExport);

				CsvFileUtils.writeCsvFile(rows, electionEventAliasToIdPath, COMMA_DELIMITER);
				if (sign) {
					signer.signFile(privateKey, electionEventAliasToIdPath);
				}

				LogHelper.log(LogAction.ELECTION_EVENT_ALIAS_TO_ID_OK, electionEventAliasToIdPath + " file generated correctly", ErrorCode.SUCCESS,
						LogSeverity.INFO);

			} catch (BaseException e) {
				LogHelper.log(LogAction.ELECTION_EVENT_ALIAS_TO_ID_KO, e, e.getErrorCode(), LogSeverity.ERROR);
			}
		} else {
			LogHelper.log(LogAction.ELECTION_EVENT_ALIAS_TO_ID_KO, "Election export json file does not exist", ErrorCode.FILE_NOT_FOUND,
					LogSeverity.ERROR);
		}
	}

	/**
	 * Generate voting card alias to id file.
	 *
	 * @param votingCardAliasPath
	 * @param electionExportPath
	 * @param printingDataDirectoryPath
	 * @param printingDataPattern
	 * @param votingCardAliasToIdPath
	 * @param privateKey
	 * @param integrationCaPath
	 * @param verifySign
	 * @param sign
	 */
	public void generateVotingCardAliasToId(final String votingCardAliasPath, final String electionExportPath, final String printingDataDirectoryPath,
			final String printingDataPattern, final String votingCardAliasToIdPath, final String privateKey, final String integrationCaPath,
			final boolean verifySign, final boolean sign) {
		if (jsonFileUtils.validateFile(electionExportPath)) {
			File electionExportFile = new File(electionExportPath);
			try {
				ElectionExport electionExport = jsonFileUtils.readFromFile(Paths.get(electionExportFile.getPath()), ElectionExport.class);

				if (verifySign) {
					verifierP7.verifyP7Signature(votingCardAliasPath, integrationCaPath);
				}
				List<VotingCardAliasToIdCSVRow> rows = VotingCardAliasToIdBuilder
						.buildVotingCardAliasToId(votingCardAliasPath, electionExport, printingDataDirectoryPath, printingDataPattern);

				CsvFileUtils.writeCsvFile(rows, votingCardAliasToIdPath, COMMA_DELIMITER);
				if (sign) {
					signer.signFile(privateKey, votingCardAliasToIdPath);
				}

				LogHelper.log(LogAction.VOTING_CARD_ALIAS_TO_ID_OK, votingCardAliasToIdPath + " file generated correctly", ErrorCode.SUCCESS,
						LogSeverity.INFO);

			} catch (BaseException e) {
				LogHelper.log(LogAction.VOTING_CARD_ALIAS_TO_ID_KO, e, e.getErrorCode(), LogSeverity.ERROR);
			}

		} else {
			LogHelper.log(LogAction.VOTING_CARD_ALIAS_TO_ID_KO, "Election export json file does not exist", ErrorCode.FILE_NOT_FOUND,
					LogSeverity.ERROR);
		}
	}

	/**
	 * Generate voting card alias ea code.
	 *
	 * @param printingDataPath
	 * @param votingCardAliasPath
	 * @param electionExportPath
	 * @param privateKey
	 * @param integrationCaPath
	 * @param verifySign
	 * @param sign
	 */
	public void generateVotingCardAliasEaCode(final String printingDataPath, final String votingCardAliasPath, final String electionExportPath,
			final String privateKey, final String integrationCaPath, final boolean verifySign, final boolean sign) {
		try {
			File printingDataDirectory = new File(printingDataPath);
			File electionExportFile = new File(electionExportPath);
			ElectionExport electionExport = jsonFileUtils.readFromFile(Paths.get(electionExportFile.getPath()), ElectionExport.class);

			if (verifySign) {
				verifierP7.verifyP7Signature(votingCardAliasPath, integrationCaPath);
			}
			VotingCardAliasEACodeBuilder.buildVotingCardAliasEaCode(printingDataDirectory, votingCardAliasPath, electionExport, privateKey, sign);

			LogHelper.log(LogAction.VOTING_CARD_ALIAS_EA_CODE_OK, "Files generated correctly", ErrorCode.SUCCESS, LogSeverity.INFO);
		} catch (BaseException e) {
			LogHelper.log(LogAction.VOTING_CARD_ALIAS_EA_CODE_KO, e, e.getErrorCode(), LogSeverity.ERROR);
		}
	}

	/**
	 * Updates the data config's options with prime numbers and ids.
	 *
	 * @param dataConfigPath
	 * @param electionExportPath
	 * @param newDataConfigPath
	 * @param privateKey
	 * @param integrationCaPath
	 * @param verifySign
	 * @param sign
	 */
	public void updateDataConfigWithPrimeNumbers(final String dataConfigPath, final String electionExportPath, final String newDataConfigPath,
			final String privateKey, final String integrationCaPath, final boolean verifySign, final boolean sign) {
		try {
			LogHelper.log(LogAction.DATA_CONFIG, "Starting update of " + dataConfigPath, LogSeverity.INFO);

			ElectionExport electionExport = jsonFileUtils.readFromFile(Paths.get(electionExportPath), ElectionExport.class);
			if (verifySign) {
				verifierP7.verifyP7Signature(dataConfigPath, integrationCaPath);
			}
			DataConfig dataConfig = jsonFileUtils.readFromFile(Paths.get(dataConfigPath), DataConfig.class);

			DataConfig updatedDataConfig = dataConfigBuilder.update(dataConfig, electionExport);

			jsonFileUtils.writeToFile(updatedDataConfig, newDataConfigPath);
			if (sign) {
				signer.signFile(privateKey, newDataConfigPath);
			}

			LogHelper.log(LogAction.DATA_CONFIG_OK, newDataConfigPath + " updated successfully", ErrorCode.SUCCESS, LogSeverity.INFO);
		} catch (BaseException e) {
			LogHelper.log(LogAction.DATA_CONFIG_KO, e, e.getErrorCode(), LogSeverity.ERROR);
		}
	}
}
