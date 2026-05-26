/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	input,
	output,
} from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { getAccumulation, isEligible } from '@vp/voter-portal-util-helpers';
import {
	Candidate,
	ChosenCandidate,
	ElectionInformation,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-modal-candidate-selector',
	templateUrl: './modal-candidate-selector.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [TranslateTextPipe, TranslatePipe, IconComponent],
})
export class ModalCandidateSelectorComponent implements AfterContentInit {
	readonly electionInformation = input.required<ElectionInformation>();
	readonly candidate = input.required<Candidate>();
	readonly isSelected = input.required<boolean>();
	readonly candidatesChosenInCurrentElection =
		input.required<Array<ChosenCandidate>>();
	readonly candidatesChosenInPrimaryElection = input.required<
		Array<ChosenCandidate> | undefined
	>();
	readonly isSelectionFull = input<boolean>(false);
	readonly accumulationCount = input<number>(0);

	selectedChange = output<void>();
	accumulateChange = output<void>();

	isEligible!: boolean;
	candidateAccumulation!: number;

	get isEnabled(): boolean {
		return (
			this.isEligible &&
			!(this.isSelectionFull() && !this.isSelected())
		);
	}

	ngAfterContentInit() {
		this.isEligible = isEligible(
			this.candidate(),
			this.candidatesChosenInPrimaryElection(),
		);
		this.candidateAccumulation = getAccumulation(
			this.candidate(),
			this.candidatesChosenInCurrentElection(),
		);
	}
}
