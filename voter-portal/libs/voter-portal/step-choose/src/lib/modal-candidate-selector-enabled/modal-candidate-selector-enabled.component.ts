/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	ChangeDetectionStrategy,
	Component,
	inject,
	input,
} from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { Candidate, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-modal-candidate-selector-enabled',
	templateUrl: './modal-candidate-selector-enabled.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [IconComponent, TranslatePipe, TranslateTextPipe],
})
export class ModalCandidateSelectorEnabledComponent {
	readonly candidate = input.required<Candidate>();
	readonly isAlreadySelected = input.required<boolean>();

	private readonly modal = inject(NgbActiveModal);

	selectCandidate() {
		this.modal.close(this.candidate());
	}
}
