/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';

@Component({
	selector: 'vp-modal-candidate-write-in-selector',
	templateUrl: './modal-candidate-write-in-selector.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [IconComponent, TranslatePipe],
})
export class ModalCandidateWriteInSelectorComponent {
	private readonly modal = inject(NgbActiveModal);

	selectWriteIn() {
		this.modal.close();
	}
}
