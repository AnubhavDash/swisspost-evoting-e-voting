/*
 * (c) Copyright 2022 Swiss Post Ltd.
 */
package ch.post.it.evoting.configuration.core.export.rest.assembly;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mockito;
import org.mockito.junit.MockitoJUnitRunner;

import ch.post.it.evoting.backoffice.election.information.model.entity.Attribute;
import ch.post.it.evoting.backoffice.election.information.model.entity.Option;
import ch.post.it.evoting.backoffice.election.information.model.entity.Question;
import ch.post.it.evoting.configuration.core.export.rest.resource.OptionExportResource;

/**
 * The class for testing exporting Option list.
 */
@RunWith(MockitoJUnitRunner.class)
public class OptionExportResourceListBuilderTest {

	@InjectMocks
	private final OptionExportResourceListBuilder classUnderTest = new OptionExportResourceListBuilder();

	@Test
	public void testBuildHappyPathDDNB() {

		final Set<Question> questions = new HashSet<>();

		final Attribute attributeQuestion = generateAttribute("26d0d77f147c4620b9264977feb868f7", true, 0, "dd-nb");
		final Attribute attributeAnswer1 = generateAttribute("9b9434cd5d5e43bab2b9e064aa0d12e0", false, 0, "dd-nb1");
		final Attribute attributeAnswer2 = generateAttribute("cf2a9da6b424478fa5e535b0174c5e26", false, 1, "dd-nb2");
		final Attribute attributeBlankAnswer = generateAttribute("cf2a9da6b42447bab2b9e064aa0d12e0", false, -1, "Blank Question");

		final Set<Option> options = new HashSet<>();
		final Option optionAnswer1 = new Option();
		optionAnswer1.setId("79a5db862772463290870cd67f343776");
		optionAnswer1.setAttribute(attributeAnswer1);
		options.add(optionAnswer1);

		final Option optionAnswer2 = new Option();
		optionAnswer2.setId("8bb64eaef5d34da7b142e94eaf93b31f");
		optionAnswer2.setAttribute(attributeAnswer2);
		options.add(optionAnswer2);

		final Option optionBlank = new Option();
		optionBlank.setId("d6c1e4e93ad8446f9a1e2e597b00ffdd");
		optionBlank.setAttribute(attributeBlankAnswer);
		options.add(optionBlank);

		final Question question = new Question();
		question.setAttribute(attributeQuestion);
		question.setBlankAttribute(attributeBlankAnswer);
		question.addOptions(options);

		questions.add(question);

		/* Execution */
		final List<OptionExportResource> optionsExportResource = classUnderTest.build(questions);

		optionsExportResource.sort(Comparator.comparing(OptionExportResource::getId));

		/* Verifications */

		assertEquals(3, optionsExportResource.size());

		final OptionExportResource optionExportResource0 = optionsExportResource.get(0);

		assertEquals(optionAnswer1.getId(), optionExportResource0.getId());
		assertEquals(attributeAnswer1.getId(), optionExportResource0.getAttribute());
		assertEquals("1", optionExportResource0.getRepresentation());

		final OptionExportResource optionExportResource1 = optionsExportResource.get(1);

		assertEquals(optionAnswer2.getId(), optionExportResource1.getId());
		assertEquals(attributeAnswer2.getId(), optionExportResource1.getAttribute());
		assertEquals("1", optionExportResource1.getRepresentation());

		final OptionExportResource optionExportResourceBlank = optionsExportResource.get(2);

		assertEquals(optionBlank.getId(), optionExportResourceBlank.getId());
		assertEquals(attributeBlankAnswer.getId(), optionExportResourceBlank.getAttribute());
		assertEquals("1", optionExportResourceBlank.getRepresentation());

	}

	private Attribute generateAttribute(final String id, final Boolean correctness, final Integer order, final String alias) {
		final Attribute result = new Attribute();
		result.setId(id);
		result.setCorrectness(correctness);
		result.setOrder(order);
		result.setAlias(alias);
		result.setExtraDataType("NONE");

		return result;
	}

	@Test
	public void testBatchSplit() {
		int maxOptionsPerBatch = 10;
		int numOptions = 198;
		int expectedBatchSize = 20;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 10;
		numOptions = 1908;
		expectedBatchSize = 191;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 10;
		numOptions = 10;
		expectedBatchSize = 1;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 2;
		numOptions = 199;
		expectedBatchSize = 100;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 1;
		numOptions = 199;
		expectedBatchSize = 199;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 10;
		numOptions = 1;
		expectedBatchSize = 1;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 1000;
		numOptions = 1;
		expectedBatchSize = 1;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 10;
		numOptions = 9;
		expectedBatchSize = 1;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);

		maxOptionsPerBatch = 10;
		numOptions = 11;
		expectedBatchSize = 2;
		testIndividualSplit(maxOptionsPerBatch, numOptions, expectedBatchSize);
	}

	private void testIndividualSplit(final int maxOptionsPerBatch, final int numOptions, final int expectedBatchSize) {
		final Set<Option> options = new HashSet<>();
		for (int i = 0; i < numOptions; i++) {
			options.add(Mockito.mock(Option.class));
		}
		final List<Set<Option>> splitSetIntoBatches = OptionExportResourceListBuilder.splitSetIntoBatches(options, maxOptionsPerBatch);
		assertEquals(expectedBatchSize, splitSetIntoBatches.size());
		int totalSize = 0;
		for (final Set<Option> set : splitSetIntoBatches) {
			totalSize += set.size();
			assertTrue(maxOptionsPerBatch >= set.size());
		}
		assertEquals(numOptions, totalSize);
	}
}
