/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.online.process.upload;

import static ch.post.it.evoting.cryptoprimitives.collection.ImmutableList.toImmutableList;
import static ch.post.it.evoting.evotinglibraries.domain.validations.Validations.validateUUID;

import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.scheduler.Schedulers;

import ch.post.it.evoting.cryptoprimitives.collection.ImmutableList;
import ch.post.it.evoting.evotinglibraries.domain.validations.FailedValidationException;
import ch.post.it.evoting.securedatamanager.shared.process.SetupComponentCMTablePayloadService;

/**
 * Service which uploads setup component CMTable payload files to the voter portal.
 */
@Service
@ConditionalOnProperty(prefix = "role", name = { "isSetup", "isTally" }, havingValue = "false")
public class UploadReturnCodesMappingTableService {

	private static final Logger LOGGER = LoggerFactory.getLogger(UploadReturnCodesMappingTableService.class);

	private final long maxRequestBodySize;
	private final SetupComponentCMTablePayloadService setupComponentCMTablePayloadService;
	private final UploadReturnCodesMappingTableRepository uploadReturnCodesMappingTableRepository;

	public UploadReturnCodesMappingTableService(
			@Value("${sdm.process.upload.max-request-size}")
			final long maxRequestBodySize,
			final SetupComponentCMTablePayloadService setupComponentCMTablePayloadService,
			final UploadReturnCodesMappingTableRepository uploadReturnCodesMappingTableRepository) {
		this.maxRequestBodySize = maxRequestBodySize;
		this.setupComponentCMTablePayloadService = setupComponentCMTablePayloadService;
		this.uploadReturnCodesMappingTableRepository = uploadReturnCodesMappingTableRepository;
	}

	/**
	 * Uploads the available return codes mapping tables to the voter portal.
	 *
	 * @param electionEventId       the election event id. Must be non-null and a valid UUID.
	 * @param verificationCardSetId the verification card set id. Must be non-null and a valid UUID.
	 * @throws FailedValidationException if {@code electionEventId} or {@code verificationCardSetId} is invalid.
	 */
	public void upload(final String electionEventId, final String verificationCardSetId) {
		validateUUID(electionEventId);
		validateUUID(verificationCardSetId);

		final int chunkCount = setupComponentCMTablePayloadService.getChunkCount(electionEventId, verificationCardSetId);

		LOGGER.debug("Uploading setup component CMTable payloads... [electionEventId: {}, verificationCardSetId: {}, chunkCount: {}]",
				electionEventId, verificationCardSetId, chunkCount);

		final AtomicLong consumedBytes = new AtomicLong(0);

		Flux.range(0, chunkCount)
				.transform(flux -> splitFluxBySize(flux, electionEventId, verificationCardSetId, consumedBytes, maxRequestBodySize))
				.publishOn(Schedulers.boundedElastic())
				.flatMap(chunkIdList ->
						Flux.fromIterable(chunkIdList)
								.publishOn(Schedulers.boundedElastic())
								.map(chunkId -> setupComponentCMTablePayloadService.load(electionEventId, verificationCardSetId, chunkId))
								.collect(toImmutableList())
				)
				.doOnNext(
						list -> {
							uploadReturnCodesMappingTableRepository.upload(electionEventId, verificationCardSetId, list);

							LOGGER.info(
									"Upload of batch started. [electionEventId: {}, verificationCardSetId: {}, batchSize: {}]", electionEventId,
									verificationCardSetId, list.size());
						})
				.doOnComplete(() ->
						// All chunks have been sent.
						LOGGER.info(
								"Successfully uploaded setup component CMTable payloads. [electionEventId: {}, verificationCardSetId: {}, chunkCount: {}]",
								electionEventId, verificationCardSetId, chunkCount))
				.blockLast();
	}

	private Flux<ImmutableList<Integer>> splitFluxBySize(final Flux<Integer> flux, final String electionEventId, final String verificationCardSetId,
			final AtomicLong consumedBytes, final long maxSize) {

		return flux.bufferUntil(_ -> {
			final long payloadSize = setupComponentCMTablePayloadService.getPayloadSize(electionEventId, verificationCardSetId);
			final long actualConsumption = consumedBytes.addAndGet(payloadSize);
			if (actualConsumption > maxSize) {
				LOGGER.debug("size limit reached, cutting the flux after this element [actualConsumption: {}, limit: {}]", actualConsumption,
						maxSize);
				consumedBytes.set(0);
				return true;
			}
			return false;
		}, false).map(ImmutableList::from);
	}

}
