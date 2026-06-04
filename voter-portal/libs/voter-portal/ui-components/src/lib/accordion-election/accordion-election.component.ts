/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgTemplateOutlet } from '@angular/common';
import {
	Component,
	TemplateRef,
	computed,
	contentChild,
	contentChildren,
	input,
} from '@angular/core';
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
import { ElectionCandidateGroupDirective } from 'libs/voter-portal/ui-components/src/lib/accordion-election/election-candidate-group.directive';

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
	readonly candidateHeaderTemplate = contentChild<TemplateRef<{}>>(
		'candidateHeaderTemplate',
	);
	readonly positionTemplate =
		contentChild<TemplateRef<{ emptyPosition: EmptyPosition }>>(
			'positionTemplate',
		);

	readonly candidateGroups = contentChildren(ElectionCandidateGroupDirective);

	readonly electionInformation = input.required<ElectionInformation>();
	readonly filledPositionCount = input<number>();
	readonly headingLevel = input(3);

	readonly numberOfMandates = computed(
		() => this.electionInformation().election.numberOfMandates,
	);
}
