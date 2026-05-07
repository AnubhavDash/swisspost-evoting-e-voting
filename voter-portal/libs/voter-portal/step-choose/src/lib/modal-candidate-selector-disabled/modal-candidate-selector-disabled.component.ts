/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { TranslatePipe } from '@ngx-translate/core';
import { ConditionallyDescribedByDirective } from '@vp/voter-portal-ui-directives';

let nextIndex = 0;

@Component({
	selector: 'vp-modal-candidate-selector-disabled',
	templateUrl: './modal-candidate-selector-disabled.component.html',
	changeDetection: ChangeDetectionStrategy.OnPush,
	imports: [ConditionallyDescribedByDirective, TranslatePipe],
})
export class ModalCandidateSelectorDisabledComponent {
	readonly isEligible = input.required<boolean>();
	readonly isSelectedOnCurrentPosition = input.required<boolean>();
	readonly hasReachedMaximumAccumulation = input.required<boolean>();
	readonly maximumAccumulation = input.required<number>();

	selectorIndex = nextIndex++;
}
