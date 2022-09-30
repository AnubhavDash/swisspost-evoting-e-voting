/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.ech.converter.utils;

import ch.post.it.evoting.ech.converter.constants.Attributes;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.Configuration;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.ElectionInformationType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.PropertyType;
import ch.post.it.evoting.tools.commons.model.gravity.evotingConfig.UiPropertiesType;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.AttributeList;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.AttributeProperties;
import ch.post.it.evoting.tools.commons.model.integration.electionImport.CandidateList;

import java.util.*;

/**
 * The type Properties file utils.
 */
public class PropertiesUtils {

    public AttributeProperties read(Configuration eVotingConfig, String electionId, Set<String> languageSet) throws ValidationException {

        AttributeProperties attProperties = null;

        // Get properties tag from eVotingConfig
        UiPropertiesType uiProperties = getPropertiesFromConfig(eVotingConfig, electionId);

        if (uiProperties != null) {

            attProperties = new AttributeProperties();
            // Get properties for lists
            attProperties.setAttributeList(getAttributesForLists(eVotingConfig, uiProperties, languageSet, electionId));

            // Get properties for candidates
            attProperties.setCandidateList(getAttributesForCandidates(uiProperties, languageSet, electionId));

            // Get properties for apparentment and sous apparentment
            attProperties.getApparentmentList()
                    .add(getSpecificAttribute(Attributes.APPARENTMTENT_KEY, Attributes.APPARENTMTENT_TYPE, Attributes.APPARENTMTENT_ATT, uiProperties,
                            languageSet, electionId));
            attProperties.getSousApparentmentList().add(getSpecificAttribute(Attributes.SOUS_APPARENTMTENT_KEY, Attributes.SOUS_APPARENTMTENT_TYPE,
                    Attributes.SOUS_APPARENTMTENT_ATT, uiProperties, languageSet, electionId));

            // Get properties for initial accumulation
            attProperties.getInitialAccumulationList()
                    .add(getSpecificAttribute(Attributes.INITIAL_CUMUL_KEY, Attributes.INITIAL_CUMUL_TYPE, Attributes.INITIAL_CUMUL_ATT, uiProperties,
                            languageSet, electionId));

            // Get properties for position on list
            attProperties.getPositionOnListList()
                    .add(getSpecificAttribute(Attributes.POSITION_ON_LIST_KEY, Attributes.POSITION_ON_LIST_TYPE, Attributes.POSITION_ON_LIST_ATT,
                            uiProperties, languageSet, electionId));
        }

        return attProperties;
    }

    /**
     * Method to get the attributes for the lists
     */
    private LinkedList<AttributeList> getAttributesForLists(Configuration eVotingConfig, UiPropertiesType uiProperties, Set<String> languageSet,
                                                            String electionId) throws ValidationException {
        LinkedList<AttributeList> list = new LinkedList<>();

        for (int i = Attributes.MIN_LIST_ATT; i < Attributes.MAX_LIST_ATT + 1; i++) {
            AttributeList attributeList = getAttributeList(Attributes.LIST_ATT + Attributes.ATT + "." + i + ".", uiProperties, languageSet, i,
                    electionId);
            // Add validation to attributes start from 1
            if (list.isEmpty() && attributeList == null && !hasOnlyCandidateElection(eVotingConfig)) {
                throw new ValidationException("The uiProperty with key 'list.attribute' does not start from 1 for election " + electionId,
                        ErrorCode.CONTENT_NOT_VALID);
            }
            if (attributeList != null) {
                list.add(attributeList);
            }
        }

        return list;
    }

    /**
     * Method to get the attributes for the candidates
     */
    private LinkedList<CandidateList> getAttributesForCandidates(UiPropertiesType uiProperties, Set<String> languageSet, String electionId)
            throws ValidationException {
        LinkedList<CandidateList> list = new LinkedList<>();

        for (int i = Attributes.MIN_CAND_ATT; i < Attributes.MAX_CAND_ATT + 1; i++) {
            CandidateList candidateList = getCandidates(Attributes.CAND_ATT + Attributes.ATT + "." + i + ".", uiProperties, languageSet, i,
                    electionId);
            // Add validation to attributes start from 1
            if (list.isEmpty() && candidateList == null) {
                throw new ValidationException("The uiProperty with key 'candidate.attribute' does not start from 1 for election " + electionId,
                        ErrorCode.CONTENT_NOT_VALID);
            }
            if (candidateList != null) {
                list.add(candidateList);
            }
        }

        return list;
    }

    /**
     * Method to get the candidate list
     */
    private CandidateList getCandidates(String key, UiPropertiesType uiProperties, Set<String> languageSet, int numberOfAttribute, String electionId)
            throws ValidationException {

        CandidateList item = null;

        // Set type
        String type = getProperty(key + Attributes.TEXT, uiProperties, electionId);
        if (type != null) {
            item = new CandidateList();
            item.setType(type);

            // Set key
            item.setKey(Attributes.ATT + numberOfAttribute);

            // Set translations and headers
            Map<String, String> translations = new HashMap<>();
            Map<String, String> headers = new HashMap<>();
            for (String lang : languageSet) {
                // Set translation
                String translationKey = key + Attributes.TEXT + "." + Attributes.TRANSLATION + lang;
                String translationValue = getProperty(translationKey, uiProperties, electionId);

                if (translationValue != null) {
                    translations.put(lang, translationValue);
                }

                // Set header
                String headerKey = key + Attributes.HEADER + "." + Attributes.TRANSLATION + lang;
                String headerValue = getProperty(headerKey, uiProperties, electionId);
                if (headerValue != null) {
                    headers.put(lang, headerValue);
                }
            }

            if (!translations.isEmpty() && translations.size() == languageSet.size()) {
                item.setTranslation(translations);
            } else {
                throw new ValidationException("Missing translations for text attribute " + type + " in uiProperties tag for election " + electionId,
                        ErrorCode.CONTENT_NOT_VALID);
            }

            if (!headers.isEmpty() && headers.size() == languageSet.size()) {
                item.setHeader(headers);
            } else {
                throw new ValidationException("Missing translations for header attribute " + type + " in uiProperties tag for election " + electionId,
                        ErrorCode.CONTENT_NOT_VALID);
            }
        }

        return item;
    }

    /**
     * Method to get the attribute list
     */
    private AttributeList getAttributeList(String key, UiPropertiesType uiProperties, Set<String> languageSet, int numberOfAttribute,
                                           String electionId) throws ValidationException {
        AttributeList item = null;

        // Set type
        String type = getProperty(key + Attributes.TEXT, uiProperties, electionId);
        if (type != null) {
            item = new AttributeList();
            item.setType(type);

            // Set key
            item.setKey(Attributes.ATT + numberOfAttribute);

            // Set value in language
            Map<String, String> translations = new HashMap<>();
            for (String lang : languageSet) {
                String translationKey = key + Attributes.HEADER + "." + Attributes.TRANSLATION + lang;
                String langValue = getProperty(translationKey, uiProperties, electionId);
                if (langValue != null) {
                    translations.put(lang, langValue);
                }
            }
            if (!translations.isEmpty() && translations.size() == languageSet.size()) {
                item.setTranslation(translations);
            } else {
                throw new ValidationException("Missing translations for attribute " + type + " in uiProperties tag for election " + electionId,
                        ErrorCode.CONTENT_NOT_VALID);
            }
        }

        return item;
    }

    /**
     * Method to get apparentment attribute.
     */
    private AttributeList getSpecificAttribute(String key, String type, String att, UiPropertiesType uiProperties, Set<String> languageSet,
                                               String electionId) {

        AttributeList attribute = new AttributeList();
        attribute.setType(type);
        attribute.setKey(att);

        Map<String, String> translations = new HashMap<>();
        for (String lang : languageSet) {
            String langValue = getProperty(key + lang, uiProperties, electionId);
            if (langValue != null) {
                translations.put(lang, langValue);
            }
        }
        if (!translations.isEmpty() && translations.size() == languageSet.size()) {
            attribute.setTranslation(translations);
        } else {
            LogHelper.log(LogAction.ELECTION_IMPORT,
                    "Missing translations for default header attribute " + type + " in uiProperties tag for election " + electionId,
                    LogSeverity.WARNING);
        }

        return attribute;
    }

    /**
     * Get value in properties for given key
     */
    private String getProperty(String key, UiPropertiesType uiProperties, String electionId) {

        String property = null;

        if (uiProperties != null && uiProperties.getProperty() != null && !uiProperties.getProperty().isEmpty()) {
            // Find element with the given key in properties
            Optional<PropertyType> optional = uiProperties.getProperty().stream().filter(p -> p.getKey().equals(key)).findFirst();
            // Check if element is present
            if (optional.isPresent()) {
                property = optional.get().getValue();
            } else {
                LogHelper.log(LogAction.ELECTION_IMPORT, "The key " + key + " is not present in uiProperties tag for election " + electionId,
                        LogSeverity.WARNING);
            }
        }

        return property;
    }

    private UiPropertiesType getPropertiesFromConfig(Configuration eVotingConfig, String electionId) throws ValidationException {

        UiPropertiesType propertiesFromConfig = null;

        if (eVotingConfig == null) {
            throw new ValidationException("eVotingConfig is null", ErrorCode.CONTENT_NOT_VALID);
        }
        if (eVotingConfig.getContest() == null) {
            throw new ValidationException("Contest in eVotingConfig is null", ErrorCode.CONTENT_NOT_VALID);
        }
        if (electionId == null || electionId.isEmpty()) {
            throw new ValidationException("Election Id getting uiProperties is null", ErrorCode.CONTENT_NOT_VALID);
        }

        if (eVotingConfig.getContest().getElectionInformation() != null && !eVotingConfig.getContest().getElectionInformation().isEmpty()) {
            // First check if election has uiProperties, otherwise get them from
            // global
            Optional<ElectionInformationType> opElection = eVotingConfig.getContest().getElectionInformation().stream()
                    .filter(e -> e.getElection().getElectionIdentification().equals(electionId)).findFirst();
            if (opElection.isPresent() && opElection.get().getElection().getUiProperties() != null) {
                propertiesFromConfig = opElection.get().getElection().getUiProperties();
            } else if (eVotingConfig.getContest().getUiProperties() == null) {
                throw new ValidationException("The tag uiProperties cannot be null for the elction " + electionId, ErrorCode.CONTENT_NOT_VALID);
            } else {
                propertiesFromConfig = eVotingConfig.getContest().getUiProperties();
            }
        }

        return propertiesFromConfig;
    }

    /**
     * This method checks if an onlyCandidates election exists.
     */
    private boolean hasOnlyCandidateElection(Configuration eVotingConfig) {

        boolean onlyCandidateElection = false;

        if (eVotingConfig != null && eVotingConfig.getContest() != null && eVotingConfig.getContest().getElectionInformation() != null
                && !eVotingConfig.getContest().getElectionInformation().isEmpty()) {
            for (ElectionInformationType election : eVotingConfig.getContest().getElectionInformation()) {
                if (election.getList() == null || election.getList().isEmpty() || (election.getList().size() == 1 && election.getList().get(0)
                        .isListEmpty())) {
                    onlyCandidateElection = true;
                }
            }
        }

        return onlyCandidateElection;
    }

}
