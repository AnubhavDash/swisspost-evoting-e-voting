/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, inject, input, OnInit } from '@angular/core';
import { NgbActiveModal, NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import {
	Candidate,
	CandidatePosition,
	List,
	SortByPipe,
	TranslatableText,
	TranslateTextPipe,
} from 'e-voting-libraries-ui-kit';

interface ListCandidate {
	positionOnList: number;
	displayCandidateLine1: TranslatableText;
}

@Component({
	selector: 'vp-modal-list-selector',
	templateUrl: './modal-list-selector.component.html',
	imports: [
		IconComponent,
		NgbCollapse,
		TranslatePipe,
		TranslateTextPipe,
		SortByPipe,
	],
})
export class ModalListSelectorComponent implements OnInit {
	readonly list = input.required<List>();
	readonly candidates = input.required<Candidate[]>();
	readonly isSelected = input.required<boolean>();

	listCandidates: ListCandidate[] = [];
	areDetailsCollapsed = true;

	private readonly modal: NgbActiveModal = inject(NgbActiveModal);

	ngOnInit(): void {
		this.listCandidates = this.list()
			.candidatePositions.map(
				(candidatePosition: CandidatePosition) =>
					({
						positionOnList: candidatePosition.positionOnList,
						displayCandidateLine1: this.candidates().find(
							(candidate) =>
								candidate.candidateIdentification ===
								candidatePosition.candidateIdentification,
						)?.displayCandidateLine1,
					}) as ListCandidate,
			)
			.filter(
				(listCandidate: ListCandidate) =>
					listCandidate.displayCandidateLine1 !== undefined,
			);
	}

	selectList(): void {
		this.modal.close(this.list());
	}
}
