/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {
	AfterContentInit,
	ChangeDetectionStrategy,
	Component,
	ElementRef,
	HostListener,
	inject,
	input,
} from '@angular/core';

@Component({
	selector: 'vp-answer',
	template: ` <ng-content /> `,
	changeDetection: ChangeDetectionStrategy.OnPush,
	host: {
		'[class.active]': 'isActive()',
	},
})
export class AnswerComponent implements AfterContentInit {
	readonly isActive = input<boolean>();

	formControl: HTMLInputElement | null = null;
	private readonly el = inject(ElementRef);

	ngAfterContentInit() {
		this.formControl = this.el.nativeElement.querySelector('input');
	}

	@HostListener('click', ['$event'])
	handleClick(e: MouseEvent) {
		if (!this.formControl) return;

		const target = e.target as Element;
		const isFormControl = target.isEqualNode(this.formControl);
		const isFormControlLabel =
			target.localName === 'label' &&
			target.getAttribute('for') === this.formControl.id;

		this.formControl.focus();

		if (!isFormControl && !isFormControlLabel) {
			this.formControl.click();
		}
	}
}
