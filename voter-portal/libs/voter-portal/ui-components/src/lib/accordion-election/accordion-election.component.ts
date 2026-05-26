/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import { Component, TemplateRef, contentChild, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import {
	AccordionComponent,
	DynamicHeadingComponent,
} from '@vp/shared-ui-components';
import {
	ElectionInformation,
	EmptyPosition,
	SortByPipe,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-accordion-election',
	templateUrl: './accordion-election.component.html',
	imports: [
		AccordionComponent,
		DynamicHeadingComponent,
		NgTemplateOutlet,
		TranslatePipe,
		TranslateTextPipe,
		SortByPipe,
	],
})
export class AccordionElectionComponent {
	readonly listTemplate = contentChild<TemplateRef<{}>>('listTemplate');
	readonly candidateHeaderTemplate = contentChild<TemplateRef<{}>>('candidateHeaderTemplate');
	readonly candidateTemplate = contentChild<
		TemplateRef<{
			emptyPosition: EmptyPosition;
		}>
	>('candidateTemplate');
	readonly electionInformation = input.required<ElectionInformation>();
	readonly chosenCandidateCount = input<number>();
	readonly headingLevel = input(3);

	get numberOfMandates(): number {
		return this.electionInformation().election.numberOfMandates;
	}
}
