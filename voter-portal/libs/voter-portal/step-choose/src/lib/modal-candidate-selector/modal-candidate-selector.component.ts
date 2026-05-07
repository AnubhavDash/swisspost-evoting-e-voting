/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	input,
} from '@angular/core';
import { getAccumulation, isEligible } from '@vp/voter-portal-util-helpers';
import {
	Candidate,
	ChosenCandidate,
	ElectionInformation,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { ModalCandidateSelectorDisabledComponent } from '../modal-candidate-selector-disabled/modal-candidate-selector-disabled.component';
import { ModalCandidateSelectorEnabledComponent } from '../modal-candidate-selector-enabled/modal-candidate-selector-enabled.component';

@Component({
	selector: 'vp-modal-candidate-selector',
	templateUrl: './modal-candidate-selector.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [
		ModalCandidateSelectorEnabledComponent,
		ModalCandidateSelectorDisabledComponent,
		TranslateTextPipe,
	],
})
export class ModalCandidateSelectorComponent implements AfterContentInit {
	readonly electionInformation = input.required<ElectionInformation>();
	readonly candidate = input.required<Candidate>();
	readonly isSelectedOnCurrentPosition = input.required<boolean>();
	readonly candidatesChosenInCurrentElection =
		input.required<Array<ChosenCandidate>>();
	readonly candidatesChosenInPrimaryElection = input.required<
		Array<ChosenCandidate> | undefined
	>();

	isEligible!: boolean;
	candidateAccumulation!: number;
	hasReachedMaximumAccumulation!: boolean;

	ngAfterContentInit() {
		this.isEligible = isEligible(
			this.candidate(),
			this.candidatesChosenInPrimaryElection(),
		);
		this.candidateAccumulation = getAccumulation(
			this.candidate(),
			this.candidatesChosenInCurrentElection(),
		);
		this.hasReachedMaximumAccumulation =
			this.candidateAccumulation ===
			this.electionInformation().election.candidateAccumulation;
	}
}
