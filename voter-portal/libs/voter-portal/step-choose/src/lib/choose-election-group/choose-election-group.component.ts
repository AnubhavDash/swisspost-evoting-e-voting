/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { AfterContentInit, Component, inject, input } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { FormGroupFrom } from '@vp/voter-portal-util-types';
import {
	ElectionAnswers,
	ElectionTexts,
	SortByPipe,
} from 'e-voting-libraries-ui-kit';
import { ChooseElectionComponent } from '../choose-election/choose-election.component';
import { ChooseFormService } from '../choose-form.service';

@Component({
	selector: 'vp-choose-election-group',
	templateUrl: './choose-election-group.component.html',
	providers: [ChooseFormService],
	imports: [ReactiveFormsModule, ChooseElectionComponent, SortByPipe],
})
export class ChooseElectionGroupComponent implements AfterContentInit {
	readonly electionTexts = input.required<ElectionTexts>();

	electionAnswer!: FormGroupFrom<ElectionAnswers>;

	private readonly chooseFormService = inject(ChooseFormService);

	ngAfterContentInit() {
		this.electionAnswer = this.chooseFormService.createElectionAnswersFormGroup(
			this.electionTexts(),
		);
	}
}
