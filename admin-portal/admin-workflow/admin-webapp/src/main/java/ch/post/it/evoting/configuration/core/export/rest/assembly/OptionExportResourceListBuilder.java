/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Component;

import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.configuration.core.commons.logging.LogUtil;
import ch.post.it.evoting.configuration.core.export.rest.resource.OptionExportResource;

/**
 * The Class ContestExportResourceListBuilder.
 */
@Component
class OptionExportResourceListBuilder {

	static List<Set<Option>> splitSetIntoBatches(final Set<Option> options, final int maxOptionsPerBatch) {
		// partitionsCount = (division without remainder) + (if there is remainder then add 1, else add
		// 0)
		final int partitionsCount = (options.size() + maxOptionsPerBatch - 1) / maxOptionsPerBatch;
		final List<Set<Option>> splitSets = new ArrayList<>(partitionsCount);
		for (int i = 0; i < partitionsCount; i++) {
			splitSets.add(new HashSet<>());
		}

		int index = 0;
		for (final Option object : options) {
			splitSets.get(index++ % partitionsCount).add(object);
		}
		return splitSets;
	}

	public List<OptionExportResource> build(final Set<Question> questions) {

		LogUtil.info("Building list of OptionExportResource...");

		final List<OptionExportResource> optionExportResources = new ArrayList<>();

		for (final Question question : questions) {
			final Set<Option> options = question.getOptions();
			for (final Option option : options) {
				final OptionExportResource resource = new OptionExportResource();
				resource.setId(option.getId());
				resource.setAttribute(option.getAttribute().getId());
				resource.setRepresentation(BigInteger.ONE.toString());
				optionExportResources.add(resource);
			}
		}

		return optionExportResources;
	}
}
