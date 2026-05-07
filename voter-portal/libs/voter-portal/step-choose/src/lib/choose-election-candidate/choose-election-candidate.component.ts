/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { NgClass, NgTemplateOutlet } from '@angular/common';
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	DestroyRef,
	ElementRef,
	inject,
	input,
	OnChanges,
	output,
	SimpleChanges,
	viewChild,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl } from '@angular/forms';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { ConditionallyDescribedByDirective } from '@vp/voter-portal-ui-directives';
import { getAccumulation, isEligible } from '@vp/voter-portal-util-helpers';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
	Candidate,
	CandidatePosition,
	ChosenCandidate,
	ChosenWriteIn,
	ElectionInformation,
	EmptyPosition,
	TranslatableText,
	TranslateTextPipe,
	WriteInPosition,
} from 'e-voting-libraries-ui-kit';
import { ChooseElectionCandidateWriteInComponent } from '../choose-election-candidate-write-in/choose-election-candidate-write-in.component';
import { ChooseFormService } from '../choose-form.service';
import { ModalCandidateComponent } from '../modal-candidate/modal-candidate.component';

@Component({
	selector: 'vp-choose-election-candidate',
	templateUrl: './choose-election-candidate.component.html',
	providers: [ChooseFormService],
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [
		AnswerComponent,
		ChooseElectionCandidateWriteInComponent,
		NgTemplateOutlet,
		NgClass,
		ConditionallyDescribedByDirective,
		IconComponent,
		TranslatePipe,
		TranslateTextPipe,
	],
})
export class ChooseElectionCandidateComponent
	implements AfterContentInit, OnChanges
{
	readonly clearButton =
		viewChild<ElementRef<HTMLButtonElement>>('clearButton');
	readonly selectionButton =
		viewChild<ElementRef<HTMLButtonElement>>('selectionButton');
	readonly electionInformation = input.required<ElectionInformation>();
	readonly emptyPosition = input.required<EmptyPosition>();
	readonly nextAvailablePosition = input.required<number>();
	readonly candidatesChosenInCurrentElection =
		input.required<ChosenCandidate[]>();
	readonly candidatesChosenInPrimaryElection = input.required<
		Array<ChosenCandidate> | undefined
	>();
	readonly writeInsChosenInPrimaryElection = input.required<
		Array<ChosenWriteIn> | undefined
	>();
	readonly candidateAccumulated = output<Candidate>();

	chosenCandidateFormGroup!: FormGroupFrom<ChosenCandidate>;
	chosenCandidate?: Candidate;
	candidateAccumulation = 0;
	isCandidateEligible = false;
	chosenWriteInFormGroup?: FormGroupFrom<ChosenWriteIn>;
	chosenWriteInPosition?: WriteInPosition;
	isFeedbackShown: { selection?: true; accumulation?: true; deletion?: true } =
		{};

	private readonly chooseFormService = inject(ChooseFormService);
	private readonly modalService = inject(NgbModal);
	private readonly destroyRef = inject(DestroyRef);

	get headingLevel(): number {
		return this.electionInformation().lists.length === 0 ? 3 : 4;
	}

	get positionOnList(): number {
		return this.emptyPosition().positionOnList;
	}

	get numberOfMandates(): number {
		return this.electionInformation().election.numberOfMandates;
	}

	get electionIdentification(): string {
		return this.electionInformation().election.electionIdentification;
	}

	get isPositionEmpty(): boolean {
		return !this.chosenCandidate && !this.chosenWriteInPosition;
	}

	get candidateDescription(): TranslatableText | null {
		const chosenCandidateDescription =
			this.chosenCandidate?.displayCandidateLine1;
		return chosenCandidateDescription || null;
	}

	get isMaximumAccumulationReached(): boolean {
		return (
			this.candidateAccumulation ===
			this.electionInformation().election.candidateAccumulation
		);
	}

	get isAccumulationPossible(): boolean {
		return (
			this.isCandidateEligible &&
			this.nextAvailablePosition() >= 0 &&
			!this.isMaximumAccumulationReached
		);
	}

	get writeInControl(): FormControl {
		return this.chosenWriteInFormGroup?.controls.writeIn as FormControl;
	}

	ngOnChanges(changes: SimpleChanges) {
		if (changes['candidatesChosenInCurrentElection'])
			this.updateCandidateAccumulation();
		if (changes['candidatesChosenInPrimaryElection'])
			this.preventIneligibleCandidate();
	}

	ngAfterContentInit() {
		this.chosenCandidateFormGroup =
			this.chooseFormService.createChosenCandidateFormGroup(
				this.electionInformation(),
			);
		this.updateChosenCandidateWhenFromValueChanges();

		const electionInformation = this.electionInformation();
		if (electionInformation.election.writeInsAllowed) {
			this.chosenWriteInFormGroup =
				this.chooseFormService.createChosenWriteInFormGroup(
					electionInformation,
					this.positionOnList,
				);
			this.updateChosenWriteInWhenFromValueChanges();
		}

		this.updateCandidateAccumulation();
		this.preventIneligibleCandidate();
	}

	openCandidateSelectionModal() {
		const modalOptions = { fullscreen: 'xl', size: 'xl' };
		const modalRef = this.modalService.open(
			ModalCandidateComponent,
			modalOptions,
		);

		Object.assign(modalRef.componentInstance, {
			electionInformation: this.electionInformation(),
			chosenCandidate: this.chosenCandidate,
			candidatesChosenInCurrentElection:
				this.candidatesChosenInCurrentElection(),
			candidatesChosenInPrimaryElection:
				this.candidatesChosenInPrimaryElection(),
		});

		modalRef.result
			.then((chosenCandidate: Candidate) => {
				if (chosenCandidate) {
					this.selectCandidate(chosenCandidate);
				} else {
					this.selectWriteIn();
				}

				this.isFeedbackShown = { selection: true };
			})
			.catch(() => {
				/* do nothing when modal is dismissed */
			});
	}

	selectCandidate(candidate: Candidate, candidatePosition?: CandidatePosition) {
		// update candidate answer
		this.chosenCandidateFormGroup.controls.candidateIdentification.setValue(
			candidate.candidateIdentification,
		);

		const { candidateListIdentification } =
			this.chosenCandidateFormGroup.controls;
		if (candidatePosition && candidateListIdentification)
			candidateListIdentification.setValue(
				candidatePosition.candidateListIdentification,
			);

		// clear chosen write-in
		this.chosenWriteInFormGroup?.reset();
	}

	selectWriteIn() {
		if (!this.chosenWriteInFormGroup) return;

		// update write-in answer
		this.chosenWriteInFormGroup.controls.writeIn.setValue('');

		// clear chosen candidate
		this.chosenCandidateFormGroup.reset();
	}

	accumulateCandidate() {
		if (!this.chosenCandidate) return;

		this.candidateAccumulated.emit(this.chosenCandidate);
		this.isFeedbackShown = { accumulation: true };

		setTimeout(() => {
			const clearButton = this.clearButton();
			if (!this.isMaximumAccumulationReached || !clearButton) return;
			clearButton.nativeElement.focus();
		});
	}

	unselectCandidate() {
		this.chosenCandidateFormGroup.reset();
		this.chosenWriteInFormGroup?.reset();

		this.isFeedbackShown = { deletion: true };

		setTimeout(() => {
			const selectionButton = this.selectionButton();
			if (selectionButton) {
				selectionButton.nativeElement.focus();
			}
		});
	}

	removeScreenReaderFeedbacks() {
		this.isFeedbackShown = {};
	}

	/**
	 * Observes changes to the chosen candidate and find the matching candidate in the list of candidates.
	 */
	private updateChosenCandidateWhenFromValueChanges() {
		this.chosenCandidateFormGroup.controls.candidateIdentification.valueChanges
			.pipe(takeUntilDestroyed(this.destroyRef))
			.subscribe((candidateIdentification) => {
				if (candidateIdentification === null) {
					this.chosenCandidate = undefined;
					return;
				}

				this.chosenCandidate = this.electionInformation().candidates.find(
					(candidate) => {
						return (
							candidate.candidateIdentification === candidateIdentification
						);
					},
				);

				this.preventIneligibleCandidate();
			});
	}

	/**
	 * Observes changes to the chosen write-in candidate.
	 */
	private updateChosenWriteInWhenFromValueChanges() {
		if (!this.chosenWriteInFormGroup) return;

		this.chosenWriteInFormGroup.controls.writeIn.valueChanges
			.pipe(takeUntilDestroyed(this.destroyRef))
			.subscribe((writeIn) => {
				if (writeIn === null) {
					this.chosenWriteInPosition = undefined;
					return;
				}

				this.chosenWriteInPosition =
					this.electionInformation().writeInPositions[this.positionOnList - 1];
			});
	}

	/**
	 * Reset the chosenCandidateAnswer if the chosenCandidate is not eligible.
	 */
	private preventIneligibleCandidate() {
		if (!this.chosenCandidate) {
			this.isCandidateEligible = false;
			return;
		}

		this.isCandidateEligible = isEligible(
			this.chosenCandidate,
			this.candidatesChosenInPrimaryElection(),
		);

		if (!this.isCandidateEligible) this.chosenCandidateFormGroup.reset();
	}

	/**
	 * Updates the candidateAccumulation with the number of positions where the current candidate is selected.
	 */
	private updateCandidateAccumulation() {
		if (!this.chosenCandidate) {
			this.candidateAccumulation = 0;
			return;
		}

		this.candidateAccumulation = getAccumulation(
			this.chosenCandidate,
			this.candidatesChosenInCurrentElection(),
		);
	}
}
