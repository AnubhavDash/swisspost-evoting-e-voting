/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	DestroyRef,
	inject,
	OnChanges,
	signal,
	SimpleChanges,
	WritableSignal,
} from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
	FormControl,
	FormGroup,
	FormsModule,
	ReactiveFormsModule,
} from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { ClearableInputComponent } from '@vp/voter-portal-ui-components';
import {
	Candidate,
	ChosenCandidate,
	ElectionInformation,
	Eligibility,
	List,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { ModalCandidateSelectorComponent } from '../modal-candidate-selector/modal-candidate-selector.component';
import { ModalCandidateWriteInSelectorComponent } from '../modal-candidate-write-in-selector/modal-candidate-write-in-selector.component';

@Component({
	selector: 'vp-modal-candidate',
	templateUrl: './modal-candidate.component.html',
	providers: [TranslateTextPipe],
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [
		ReactiveFormsModule,
		FormsModule,
		ClearableInputComponent,
		IconComponent,
		ModalCandidateSelectorComponent,
		ModalCandidateWriteInSelectorComponent,
		TranslatePipe,
		TranslateTextPipe,
	],
})
export class ModalCandidateComponent implements AfterContentInit, OnChanges {
	electionInformation!: ElectionInformation;
	chosenCandidate!: Candidate | undefined;
	candidatesChosenInCurrentElection!: ChosenCandidate[];
	candidatesChosenInPrimaryElection!: Array<ChosenCandidate> | undefined;

	readonly activeModal = inject(NgbActiveModal);
	readonly filters = new FormGroup({
		displayCandidateLine1: new FormControl<string>('', { nonNullable: true }),
		onlyCandidatesChosenInCurrentElection: new FormControl<boolean>(false, {
			nonNullable: true,
		}),
		listIdentification: new FormControl<string | null>(null),
	});

	filteredCandidates: WritableSignal<Candidate[]> = signal([]);

	private readonly destroyRef = inject(DestroyRef);
	private readonly translateTextPipe = inject(TranslateTextPipe);
	private sortedCandidates: Candidate[] = [];
	private chosenCandidateIds!: ReadonlySet<
		Candidate['candidateIdentification']
	>;
	private candidateIdsByList!: ReadonlyMap<
		List['listIdentification'],
		ReadonlySet<Candidate['candidateIdentification']>
	>;

	get displayCandidateLine1() {
		return this.filters.controls.displayCandidateLine1;
	}

	get searchResultsProperties(): object {
		return {
			resultCount: this.filteredCandidates().length,
			candidateCount: this.electionInformation.candidates.length,
			searchTerm: this.displayCandidateLine1.value,
		};
	}

	ngOnChanges(changes: SimpleChanges) {
		if (changes['candidatesChosenInCurrentElection'])
			this.updateChosenCandidateIds();
	}

	ngAfterContentInit() {
		// move implicitly eligible candidates to the top of the list
		this.sortedCandidates = [
			...this.electionInformation.candidates.filter(
				(candidate) => candidate.eligibility !== Eligibility.EXPLICIT,
			),
			...this.electionInformation.candidates.filter(
				(candidate) => candidate.eligibility === Eligibility.EXPLICIT,
			),
		];

		this.updateChosenCandidateIds();

		this.filterCandidates();
		this.filters.valueChanges
			.pipe(takeUntilDestroyed(this.destroyRef))
			.subscribe(() => {
				this.filterCandidates();
			});

		if (this.electionInformation.lists.length === 0) return;

		this.candidateIdsByList = new Map(
			this.electionInformation.lists.map((list) => {
				const candidateIds = list.candidatePositions.map(
					(candidatePosition) => candidatePosition.candidateIdentification,
				);
				return [list.listIdentification, new Set(candidateIds)];
			}),
		);
	}

	private filterCandidates() {
		const {
			displayCandidateLine1,
			onlyCandidatesChosenInCurrentElection,
			listIdentification,
		} = this.filters.getRawValue();

		let candidates = this.sortedCandidates;

		const candidateIdsInSelectedList =
			listIdentification && this.candidateIdsByList.get(listIdentification);
		if (candidateIdsInSelectedList) {
			candidates = candidates.filter((candidate) =>
				candidateIdsInSelectedList.has(candidate.candidateIdentification),
			);
		}

		this.filteredCandidates.set(
			candidates.filter((candidate) => {
				const candidateText = this.translateTextPipe.transform(
					candidate.displayCandidateLine1,
				);
				const matchesDisplayCandidateFilter =
					!displayCandidateLine1 ||
					candidateText
						.toLowerCase()
						.includes(displayCandidateLine1.toLowerCase());
				const matchesOnlyChosenCandidatesFilter =
					!onlyCandidatesChosenInCurrentElection ||
					this.chosenCandidateIds.has(candidate.candidateIdentification);

				return (
					matchesDisplayCandidateFilter && matchesOnlyChosenCandidatesFilter
				);
			}),
		);
	}

	private updateChosenCandidateIds() {
		this.chosenCandidateIds = new Set(
			this.candidatesChosenInCurrentElection
				.map((candidate) => candidate.candidateIdentification)
				.filter(
					(candidateIdentification): candidateIdentification is string =>
						candidateIdentification !== null,
				),
		);
	}
}
