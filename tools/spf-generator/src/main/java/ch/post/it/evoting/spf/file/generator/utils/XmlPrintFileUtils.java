/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */

package ch.post.it.evoting.spf.file.generator.utils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

import javax.xml.stream.XMLStreamException;

import org.codehaus.stax2.XMLStreamWriter2;

import com.ctc.wstx.stax.WstxOutputFactory;

import ch.post.it.evoting.spf.file.generator.model.AnswerType;
import ch.post.it.evoting.spf.file.generator.model.CandidateListType;
import ch.post.it.evoting.spf.file.generator.model.CandidateType;
import ch.post.it.evoting.spf.file.generator.model.ContestType;
import ch.post.it.evoting.spf.file.generator.model.ElectionType;
import ch.post.it.evoting.spf.file.generator.model.ListType;
import ch.post.it.evoting.spf.file.generator.model.QuestionType;
import ch.post.it.evoting.spf.file.generator.model.VoteType;
import ch.post.it.evoting.spf.file.generator.model.VotingCardList;
import ch.post.it.evoting.spf.file.generator.model.VotingCardType;
import ch.post.it.evoting.tools.commons.exception.BaseException;
import ch.post.it.evoting.tools.commons.exception.ErrorCode;
import ch.post.it.evoting.tools.commons.exception.ValidationException;
import ch.post.it.evoting.tools.commons.log.LogAction;
import ch.post.it.evoting.tools.commons.log.LogHelper;
import ch.post.it.evoting.tools.commons.log.LogSeverity;

public class XmlPrintFileUtils {

	/**
	 * This element write the XML using Stax2 for the printing file.
	 *
	 * @param filePath
	 * @param vcl
	 * @throws BaseException
	 */
	public static void writeXML(String filePath, VotingCardList vcl) throws BaseException {

		LogHelper.log(LogAction.SPF, "Starting writing XML", LogSeverity.DEBUG);

		if (filePath == null || filePath.isEmpty()) {
			throwValidationException("The given path is empty");
		}

		if (vcl == null) {
			throwValidationException("Element votingCardList cannot be null");
		}

		try {
			XMLStreamWriter2 writer = (XMLStreamWriter2) new WstxOutputFactory().createXMLStreamWriter(Files.newOutputStream(Paths.get(filePath)));

			writer.writeStartDocument();

			addLine(writer, 0);
			writer.writeStartElement(TagsConstants.VOTING_CARD_LIST_TAG); // start
			// votingCardList
			writer.writeDefaultNamespace(TagsConstants.NAMESPACE_ATTRIBUTE);

			// contest
			createContest(vcl.getContest(), writer);
			addLine(writer, 0);

			writer.writeEndElement(); // end votingCardList
			addLine(writer, 0);

			writer.writeEndDocument();

			writer.flush();
			writer.close();

		} catch (XMLStreamException | IOException e) {
			throw new BaseException("Error writing XML for " + filePath + ": " + e.getLocalizedMessage(), ErrorCode.GENERAL_ERROR);
		}

		LogHelper.log(LogAction.SPF, "Written XML in " + filePath, LogSeverity.DEBUG);
	}

	/**
	 * This method creates the contest element in XML
	 *
	 * @param contest
	 * @param writer
	 * @throws BaseException
	 * @throws XMLStreamException
	 */
	private static void createContest(ContestType contest, XMLStreamWriter2 writer) throws BaseException, XMLStreamException {

		if (contest == null) {
			throwValidationException("Element contest cannot be null");
		}
		addLine(writer, 1);
		writer.writeStartElement(TagsConstants.CONTEST_TAG); // start content

		// contestIdentification
		if (contest.getContestIdentification() == null || contest.getContestIdentification().isEmpty()) {
			throwValidationException("Element contestIdentification cannot be null");
		}
		addLine(writer, 2);
		writer.writeStartElement(TagsConstants.CONTEST_IDENTIFICATION_TAG);
		writer.writeCharacters(contest.getContestIdentification());
		writer.writeEndElement();

		// votingCard
		createVotingCard(contest.getVotingCard(), writer);

		addLine(writer, 1);
		writer.writeEndElement(); // end contest
	}

	/**
	 * This method creates the VotingCard element.
	 *
	 * @param votingCardList
	 * @param writer
	 * @throws BaseException
	 * @throws XMLStreamException
	 */
	private static void createVotingCard(final List<VotingCardType> votingCardList, XMLStreamWriter2 writer)
			throws BaseException, XMLStreamException {

		if (votingCardList == null || votingCardList.isEmpty()) {
			throwValidationException("Element votingCard cannot be null");
		}

		for (VotingCardType vc : votingCardList) {
			addLine(writer, 2);
			writer.writeStartElement(TagsConstants.VOTING_CARD_TAG); // start
			// votingCard

			// voterIdentification
			addLine(writer, 3);
			writer.writeStartElement(TagsConstants.VOTER_IDENTIFICATION_TAG);
			writer.writeCharacters(vc.getVoterIdentification());
			writer.writeEndElement();

			// votingCardId
			addLine(writer, 3);
			writer.writeStartElement(TagsConstants.VOTING_CARD_ID_TAG);
			writer.writeCharacters(vc.getVotingCardId());
			writer.writeEndElement();

			// startVotingKey
			addLine(writer, 3);
			writer.writeStartElement(TagsConstants.START_VOTING_KEY_TAG);
			writer.writeCharacters(vc.getStartVotingKey());
			writer.writeEndElement();

			// ballotCastingKey
			addLine(writer, 3);
			writer.writeStartElement(TagsConstants.BALLOT_CASTING_KEY_TAG);
			writer.writeCharacters(vc.getBallotCastingKey());
			writer.writeEndElement();

			// voteCastCode
			addLine(writer, 3);
			writer.writeStartElement(TagsConstants.VOTE_CAST_CODE_TAG);
			writer.writeCharacters(vc.getVoteCastCode());
			writer.writeEndElement();

			// election
			createElection(vc.getElection(), writer);

			// vote
			createVote(vc.getVote(), writer);

			addLine(writer, 2);
			writer.writeEndElement(); // end votingCard
		}
	}

	/**
	 * This method creates the Election element.
	 *
	 * @param electionList
	 * @param writer
	 * @throws ValidationException
	 * @throws XMLStreamException
	 */
	private static void createElection(List<ElectionType> electionList, XMLStreamWriter2 writer) throws ValidationException, XMLStreamException {

		if (electionList != null && !electionList.isEmpty()) {
			for (ElectionType el : electionList) {
				addLine(writer, 3);
				writer.writeStartElement(TagsConstants.ELECTON_TAG); // start
				// election

				// electionIdentification
				if (el.getElectionIdentification() == null || el.getElectionIdentification().isEmpty()) {
					throwValidationException("Element electionIdentification cannot be null");
				}
				addLine(writer, 4);
				writer.writeStartElement(TagsConstants.ELECTION_ID_TAG);
				writer.writeCharacters(el.getElectionIdentification());
				writer.writeEndElement();

				// list
				createList(el.getList(), writer);

				// candidate
				createCandidate(el.getCandidate(), writer);

				// writeinsChoiceCode
				createWriteinsChoiceCode(el.getWriteInsChoiceCode(), writer);

				addLine(writer, 3);
				writer.writeEndElement(); // end election
			}
		}
	}

	/**
	 * This method creates the List in XML.
	 *
	 * @param listList
	 * @param writer
	 * @throws XMLStreamException
	 * @throws ValidationException
	 */
	private static void createList(List<ListType> listList, XMLStreamWriter2 writer) throws XMLStreamException, ValidationException {

		if (listList != null && !listList.isEmpty()) {
			for (ListType l : listList) {

				addLine(writer, 4);
				writer.writeStartElement(TagsConstants.LIST_TAG); // start list

				// listIdentification
				if (l.getListIdentification() == null || l.getListIdentification().isEmpty()) {
					throwValidationException("Element list cannot be null");
				}
				addLine(writer, 5);
				writer.writeStartElement(TagsConstants.LIST_ID_TAG);
				writer.writeCharacters(l.getListIdentification());
				writer.writeEndElement();

				// choiceCode
				addLine(writer, 5);
				writer.writeStartElement(TagsConstants.CHOICE_CODE_TAG);
				writer.writeCharacters(l.getChoiceCode());
				writer.writeEndElement();

				// candidate
				createCandidateList(l.getCandidate(), writer);

				addLine(writer, 4);
				writer.writeEndElement(); // end list
			}
		}
	}

	/**
	 * This method creates the candidateList in the XML
	 *
	 * @param candidateListList
	 * @param writer
	 * @throws XMLStreamException
	 * @throws ValidationException
	 */
	private static void createCandidateList(List<CandidateListType> candidateListList, XMLStreamWriter2 writer)
			throws XMLStreamException, ValidationException {

		if (candidateListList != null && !candidateListList.isEmpty()) {
			for (CandidateListType candList : candidateListList) {
				addLine(writer, 5);
				writer.writeStartElement(TagsConstants.CANDIDATE_TAG); // start
				// candidate

				// candidateListId
				if (candList.getCandidateListIdentification() == null || candList.getCandidateListIdentification().isEmpty()) {
					throwValidationException("Element candidateListIdentification cannot be null");
				}
				addLine(writer, 6);
				writer.writeStartElement(TagsConstants.CANDIDATE_LIST_ID_TAG);
				writer.writeCharacters(candList.getCandidateListIdentification());
				writer.writeEndElement();

				// choiceCode
				createChoicCode(candList.getChoiceCode(), writer, 6);

				addLine(writer, 5);
				writer.writeEndElement(); // end candidate
			}
		}
	}

	/**
	 * This method creates candidate in the XML.
	 *
	 * @param candidateList
	 * @param writer
	 * @throws ValidationException
	 * @throws XMLStreamException
	 */
	private static void createCandidate(List<CandidateType> candidateList, XMLStreamWriter2 writer) throws ValidationException, XMLStreamException {

		if (candidateList != null && !candidateList.isEmpty()) {
			for (CandidateType cand : candidateList) {
				addLine(writer, 4);
				writer.writeStartElement(TagsConstants.CANDIDATE_TAG); // start
				// candidate

				// candidateIdentification
				if (cand.getCandidateIdentification() == null || cand.getCandidateIdentification().isEmpty()) {
					throwValidationException("Element candidateIdentification cannot be null");
				}
				addLine(writer, 5);
				writer.writeStartElement(TagsConstants.CANDIDATE_ID_TAG);
				writer.writeCharacters(cand.getCandidateIdentification());
				writer.writeEndElement();

				// choiceCode
				createChoicCode(cand.getChoiceCode(), writer, 5);

				addLine(writer, 4);
				writer.writeEndElement(); // end candidate
			}
		}
	}

	/**
	 * This method creates the choiceCode in XML.
	 *
	 * @param choiceCode
	 * @param writer
	 * @param level
	 * @throws ValidationException
	 * @throws XMLStreamException
	 */
	private static void createChoicCode(List<String> choiceCodeList, XMLStreamWriter2 writer, int level)
			throws ValidationException, XMLStreamException {

		if (choiceCodeList == null || choiceCodeList.isEmpty()) {
			throwValidationException("Element choiceCode cannot be null");
		}

		for (String cC : choiceCodeList) {
			addLine(writer, level);
			writer.writeStartElement(TagsConstants.CHOICE_CODE_TAG);
			writer.writeCharacters(cC);
			writer.writeEndElement();
		}

	}

	/**
	 * This method creates the writeInsChoiceCode in XML.
	 *
	 * @param writeInsChoiceCodeList
	 * @param writer
	 * @throws XMLStreamException
	 */
	private static void createWriteinsChoiceCode(List<String> writeInsChoiceCodeList, XMLStreamWriter2 writer) throws XMLStreamException {

		if (writeInsChoiceCodeList != null && !writeInsChoiceCodeList.isEmpty()) {
			for (String s : writeInsChoiceCodeList) {
				addLine(writer, 4);
				writer.writeStartElement(TagsConstants.WRITE_INS_TAG);
				writer.writeCharacters(s);
				writer.writeEndElement();
			}
		}
	}

	/**
	 * This method creates the Vote in XML
	 *
	 * @param voteList
	 * @param writer
	 * @throws XMLStreamException
	 * @throws ValidationException
	 */
	private static void createVote(List<VoteType> voteList, XMLStreamWriter2 writer) throws XMLStreamException, ValidationException {

		if (voteList != null && !voteList.isEmpty()) {

			for (VoteType v : voteList) {

				addLine(writer, 3);
				writer.writeStartElement(TagsConstants.VOTE_TAG); // start vote

				// voteIdentification
				if (v.getVoteIdentification() == null || v.getVoteIdentification().isEmpty()) {
					throwValidationException("Element voteIdentification cannot be null");
				}
				addLine(writer, 4);
				writer.writeStartElement(TagsConstants.VOTE_ID_TAG);
				writer.writeCharacters(v.getVoteIdentification());
				writer.writeEndElement();

				// question
				createQuestions(v.getQuestion(), writer);

				addLine(writer, 3);
				writer.writeEndElement(); // end vote

			}
		}
	}

	/**
	 * This method creates the Question in XML
	 *
	 * @param questionList
	 * @param writer
	 * @throws ValidationException
	 * @throws XMLStreamException
	 */
	private static void createQuestions(List<QuestionType> questionList, XMLStreamWriter2 writer) throws ValidationException, XMLStreamException {

		if (questionList == null || questionList.isEmpty()) {
			throwValidationException("Element question cannot be null");
		}

		for (QuestionType q : questionList) {

			addLine(writer, 4);
			writer.writeStartElement(TagsConstants.QUESTION_TAG); // start
			// question

			// questionIdentification
			if (q.getQuestionIdentification() == null || q.getQuestionIdentification().isEmpty()) {
				throwValidationException("Element questionIdentification cannot be null");
			}
			addLine(writer, 5);
			writer.writeStartElement(TagsConstants.QUESTION_ID_TAG);
			writer.writeCharacters(q.getQuestionIdentification());
			writer.writeEndElement();

			// answer
			createAnswer(q.getAnswer(), writer);

			addLine(writer, 4);
			writer.writeEndElement(); // end question
		}
	}

	/**
	 * This method creates the Answer in XML.
	 *
	 * @param answer
	 * @param writer
	 * @throws ValidationException
	 * @throws XMLStreamException
	 */
	private static void createAnswer(List<AnswerType> answerList, XMLStreamWriter2 writer) throws ValidationException, XMLStreamException {

		if (answerList == null || answerList.isEmpty()) {
			throwValidationException("Element answer cannot be null");
		}

		for (AnswerType a : answerList) {

			addLine(writer, 5);
			writer.writeStartElement(TagsConstants.ANSWER_TAG); // start answer

			// answerIdentification
			if (a.getAnswerIdentification() == null || a.getAnswerIdentification().isEmpty()) {
				throwValidationException("Element answer cannot be null");
			}
			addLine(writer, 6);
			writer.writeStartElement(TagsConstants.ANSWER_ID_TAG);
			writer.writeCharacters(a.getAnswerIdentification());
			writer.writeEndElement();

			// choiceCode
			addLine(writer, 6);
			writer.writeStartElement(TagsConstants.CHOICE_CODE_TAG);
			writer.writeCharacters(a.getChoiceCode());
			writer.writeEndElement();

			addLine(writer, 5);
			writer.writeEndElement(); // end answer
		}
	}

	/**
	 * This method throws ValidationException with the given message.
	 *
	 * @param message
	 * @throws ValidationException
	 */
	private static void throwValidationException(String message) throws ValidationException {
		throw new ValidationException("Error writing XML: " + message, ErrorCode.CONTENT_NOT_VALID);
	}

	/**
	 * This method adds a line to XML file and let the cursor in the given level.
	 *
	 * @param writer
	 * @throws XMLStreamException
	 */
	private static void addLine(XMLStreamWriter2 writer, int numberOfLevel) throws XMLStreamException {
		writer.writeCharacters("\n");

		for (int i = 0; i < numberOfLevel; i++) {
			writer.writeCharacters("\t");
		}
	}

}
