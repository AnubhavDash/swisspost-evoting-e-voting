/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	computed,
	DestroyRef,
	inject,
	signal,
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
import { CommonModule } from '@angular/common';

@Component({
	selector: 'vp-modal-candidate',
	templateUrl: './modal-candidate.component.html',
	providers: [TranslateTextPipe],
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [
		CommonModule,
		ReactiveFormsModule,
		FormsModule,
		ClearableInputComponent,
		IconComponent,
		ModalCandidateSelectorComponent,
		TranslatePipe,
		TranslateTextPipe,
	],
})
export class ModalCandidateComponent implements AfterContentInit {
	electionInformation!: ElectionInformation;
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
	selectedCandidateIds: WritableSignal<Set<string>> = signal(new Set<string>());
	accumulationCountById: WritableSignal<Map<string, number>> = signal(
		new Map<string, number>(),
	);

	// Full when unique selected candidates + their extra accumulated slots reach numberOfMandates
	readonly isSelectionFull = computed(() => {
		const extraCount = [...this.accumulationCountById().values()].reduce(
			(a, b) => a + b,
			0,
		);
		return (
			this.selectedCandidateIds().size + extraCount >=
			this.electionInformation.election.numberOfMandates
		);
	});

	readonly accumulationCountByCandidate = computed(() => {
		const map = new Map<string, number>();
		for (const id of this.selectedCandidateIds()) {
			// one vote by default + extras
			map.set(id, 1 + (this.accumulationCountById().get(id) ?? 0));
		}
		return map;
	});

	readonly totalVotesAssigned = computed(() =>
		[...this.accumulationCountByCandidate().values()].reduce(
			(a, b) => a + b,
			0,
		),
	);

	private readonly destroyRef = inject(DestroyRef);
	private readonly translateTextPipe = inject(TranslateTextPipe);
	private sortedCandidates: Candidate[] = [];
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

	get filteredCandidatesByList(): Array<{
		list: List;
		candidates: Candidate[];
	}> {
		return this.electionInformation.lists
			.map((list) => ({
				list,
				candidates: this.filteredCandidates().filter(
					(candidate) =>
						this.candidateIdsByList
							.get(list.listIdentification)
							?.has(candidate.candidateIdentification) ?? false,
				),
			}))
			.filter((group) => group.candidates.length > 0);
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

		const initialIds = new Set(
			this.candidatesChosenInCurrentElection
				.map((c) => c.candidateIdentification)
				.filter((id) => id !== null),
		);
		this.selectedCandidateIds.set(initialIds);

		// candidates appearing more than once are cumulated
		const idCounts = new Map<string, number>();
		for (const c of this.candidatesChosenInCurrentElection) {
			if (c.candidateIdentification) {
				idCounts.set(
					c.candidateIdentification,
					(idCounts.get(c.candidateIdentification) ?? 0) + 1,
				);
			}
		}

		const initialAccumulationCounts = new Map(
			[...idCounts.entries()]
				.filter(([, count]) => count > 1)
				.map(([id, count]) => [id, count - 1]),
		);

		this.accumulationCountById.set(initialAccumulationCounts);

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

	isCandidateSelected(candidate: Candidate): boolean {
		return this.selectedCandidateIds().has(candidate.candidateIdentification);
	}

	toggleCandidate(candidate: Candidate): void {
		const ids = new Set(this.selectedCandidateIds());
		if (ids.has(candidate.candidateIdentification)) {
			ids.delete(candidate.candidateIdentification);
			// remove all accumulations when deselecting
			const accumulationCounts = new Map(this.accumulationCountById());
			accumulationCounts.delete(candidate.candidateIdentification);
			this.accumulationCountById.set(accumulationCounts);
		} else if (!this.isSelectionFull()) {
			ids.add(candidate.candidateIdentification);
		}
		this.selectedCandidateIds.set(ids);
		this.filterCandidates();
	}

	accumulateCandidate(candidate: Candidate): void {
		if (!this.selectedCandidateIds().has(candidate.candidateIdentification))
			return;
		if (this.isSelectionFull()) return;
		const counts = new Map(this.accumulationCountById());
		const currentExtra = counts.get(candidate.candidateIdentification) ?? 0;
		if (
			currentExtra <
			this.electionInformation.election.candidateAccumulation - 1
		) {
			counts.set(candidate.candidateIdentification, currentExtra + 1);
			this.accumulationCountById.set(counts);
		}
	}

	confirmSelection(): void {
		const selected: Candidate[] = [];
		for (const id of this.selectedCandidateIds()) {
			const candidate = this.electionInformation.candidates.find(
				(c) => c.candidateIdentification === id,
			);
			if (candidate) {
				const totalCount = 1 + (this.accumulationCountById().get(id) ?? 0);
				for (let i = 0; i < totalCount; i++) {
					selected.push(candidate);
				}
			}
		}
		this.activeModal.close(selected);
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
					this.selectedCandidateIds().has(candidate.candidateIdentification);

				return (
					matchesDisplayCandidateFilter && matchesOnlyChosenCandidatesFilter
				);
			}),
		);
	}
}
