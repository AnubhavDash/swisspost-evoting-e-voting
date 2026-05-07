/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, DestroyRef, inject, OnInit } from '@angular/core';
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
	List,
	SortByPipe,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';
import { ModalListSelectorComponent } from '../modal-list-selector/modal-list-selector.component';

@Component({
	selector: 'vp-modal-list',
	templateUrl: './modal-list.component.html',
	providers: [TranslateTextPipe],
	imports: [
		ReactiveFormsModule,
		FormsModule,
		ClearableInputComponent,
		IconComponent,
		ModalListSelectorComponent,
		TranslatePipe,
		SortByPipe,
	],
})
export class ModalListComponent implements OnInit {
	lists!: List[];
	candidates!: Candidate[];
	chosenList!: List | undefined;
	readonly activeModal = inject(NgbActiveModal);
	readonly filter = new FormGroup({
		displayListLine1: new FormControl<string>('', { nonNullable: true }),
	});

	filteredLists!: List[];

	private readonly destroyRef: DestroyRef = inject(DestroyRef);
	private readonly translateTextPipe: TranslateTextPipe =
		inject(TranslateTextPipe);

	get displayListLine1() {
		return this.filter.controls.displayListLine1;
	}

	get searchResultsProperties(): object {
		return {
			resultCount: this.filteredLists.length,
			listCount: this.lists.length,
			searchTerm: this.displayListLine1.value,
		};
	}

	ngOnInit() {
		this.filterLists();
		this.filter.valueChanges
			.pipe(takeUntilDestroyed(this.destroyRef))
			.subscribe(() => {
				this.filterLists();
			});
	}

	private filterLists() {
		const { displayListLine1 } = this.filter.getRawValue();

		this.filteredLists = this.lists.filter(
			(list) =>
				!displayListLine1 ||
				this.translateTextPipe
					.transform(list.displayListLine1)
					.toLowerCase()
					.includes(displayListLine1.toLowerCase()),
		);
	}
}
