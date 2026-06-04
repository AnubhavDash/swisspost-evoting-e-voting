/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	ChangeDetectionStrategy,
	Component,
	computed,
	input,
	output,
} from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import {
	Candidate,
	ElectionInformation,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-choose-election-candidate',
	templateUrl: './choose-election-candidate.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [AnswerComponent, TranslateTextPipe, IconComponent, TranslatePipe],
})
export class ChooseElectionCandidateComponent {
	readonly electionInformation = input.required<ElectionInformation>();
	readonly filledPositionCount = input.required<number>();
	readonly chosenCandidates = input.required<Candidate[]>();
	readonly candidate = input.required<Candidate>();

	readonly deleted = output<void>();
	readonly accumulated = output<void>();

	readonly isAtMandateLimit = computed(() => {
		return (
			this.filledPositionCount() >=
			this.electionInformation().election.numberOfMandates
		);
	});

	readonly isAtAccumulationLimit = computed(() => {
		const candidateAccumulation = this.chosenCandidates().filter(
			(candidate) =>
				candidate.candidateIdentification ===
				this.candidate().candidateIdentification,
		);

		return (
			candidateAccumulation.length >=
			this.electionInformation().election.candidateAccumulation
		);
	});

	readonly canAccumulateCandidate = computed(() => {
		return !this.isAtMandateLimit() && !this.isAtAccumulationLimit();
	});

	readonly disabledAccumulationFeedback = computed(() => {
		if (this.canAccumulateCandidate()) return null;
		return {
			id:
				this.electionInformation().election.electionIdentification +
				this.candidate().candidateIdentification +
				'-accumulation-disabled-feedback',
			text: this.isAtMandateLimit()
				? 'listandcandidates.nomoreavailableseat.screenreader'
				: 'listandcandidates.maxcumulreached.screenreader',
		};
	});
}
