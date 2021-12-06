/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.controlcomponents.returncodes.domain;

import static ch.post.it.evoting.cryptoprimitives.domain.validations.UUIDValidations.validateUUID;
import static com.google.common.base.Preconditions.checkArgument;
import static com.google.common.base.Preconditions.checkNotNull;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Repository for persisting the partial Choice Return Codes allow list; containing the hashes of every valid partial Choice Return Codes.
 */
@Repository
public class AllowListRepository {

	private static final ObjectMapper mapper = new ObjectMapper();

	private static final String SAVE_ALLOW_LIST_SQL =
			"INSERT INTO CC_ALLOW_LIST (ELECTION_EVENT_ID, VERIFICATION_CARD_SET_ID, ALLOW_LIST_JSON) VALUES (?,?,?)";

	private static final String UPDATE_ALLOW_LIST_SQL =
			"UPDATE CC_ALLOW_LIST SET ALLOW_LIST_JSON=? WHERE ELECTION_EVENT_ID=? AND VERIFICATION_CARD_SET_ID=?";

	private static final String FIND_BY_ELECTION_EVENT_ID_AND_VERIFICATION_CARD_SET_ID =
			"SELECT ALLOW_LIST_JSON FROM CC_ALLOW_LIST WHERE ELECTION_EVENT_ID=? AND VERIFICATION_CARD_SET_ID=?";

	@Autowired
	private DataSource dataSource;

	public void saveAllowList(final String electionEventId, final String verificationCardSetId, final List<String> allowList) {

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		checkNotNull(allowList);
		checkArgument(allowList.stream().allMatch(Objects::nonNull), "The allowList must not contain any null.");

		try (final Connection connection = dataSource.getConnection();
				final PreparedStatement statement = connection.prepareStatement(SAVE_ALLOW_LIST_SQL)) {
			statement.setString(1, electionEventId);
			statement.setString(2, verificationCardSetId);
			statement.setBytes(3, mapper.writeValueAsString(allowList).getBytes(StandardCharsets.UTF_8));

			statement.executeUpdate();
		} catch (SQLIntegrityConstraintViolationException e) {
			throw new IllegalArgumentException(
					String.format("Already existing allow list entry. [electionEventId: %s, verificationCardSetId: %s]", electionEventId,
							verificationCardSetId), e);
		} catch (SQLException | JsonProcessingException e) {
			throw new IllegalArgumentException(
					String.format("An error occurred while saving allow list entry. [electionEventId: %s, verificationCardSetId: %s]",
							electionEventId, verificationCardSetId), e);
		}
	}

	public Optional<List<String>> findByElectionEventIdAndVerificationCardSetId(final String electionEventId, final String verificationCardSetId) {

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		try (final Connection connection = dataSource.getConnection();
				final PreparedStatement statement = connection.prepareStatement(FIND_BY_ELECTION_EVENT_ID_AND_VERIFICATION_CARD_SET_ID)) {
			statement.setString(1, electionEventId);
			statement.setString(2, verificationCardSetId);

			try (final ResultSet resultSet = statement.executeQuery()) {
				if (resultSet.next()) {
					return Optional.of(
							Arrays.asList(mapper.readValue(new String(resultSet.getBytes(1), StandardCharsets.UTF_8), String[].class)));
				} else {
					return Optional.empty();
				}
			}
		} catch (SQLException | JsonProcessingException e) {
			throw new IllegalArgumentException(
					String.format("An error occurred while retrieving the allow list.[electionEventId: %s, verificationCardSetId: %s]",
							electionEventId, verificationCardSetId), e);
		}
	}

	public void updateAllowList(final String electionEventId, final String verificationCardSetId, final List<String> allowList) {

		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);
		checkNotNull(allowList);

		try (final Connection connection = dataSource.getConnection();
				final PreparedStatement statement = connection.prepareStatement(UPDATE_ALLOW_LIST_SQL)) {
			statement.setString(2, electionEventId);
			statement.setString(3, verificationCardSetId);
			statement.setBytes(1, mapper.writeValueAsString(allowList).getBytes(StandardCharsets.UTF_8));

			statement.executeUpdate();
		} catch (SQLException | JsonProcessingException e) {
			throw new IllegalArgumentException(
					String.format("An error occurred while updating allow list. [electionEventId: %s, verificationCardSetId: %s]", electionEventId,
							verificationCardSetId));
		}
	}

}
