/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectorRef } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { TranslatePipe } from '@ngx-translate/core';
import { ConditionallyDescribedByDirective } from '@vp/voter-portal-ui-directives';
import { MockPipe } from 'ng-mocks';
import { ModalCandidateSelectorDisabledComponent } from './modal-candidate-selector-disabled.component';

describe('ModalCandidateSelectorDisabledComponent', () => {
	let component: ModalCandidateSelectorDisabledComponent;
	let fixture: ComponentFixture<ModalCandidateSelectorDisabledComponent>;

	function detectChanges() {
		fixture.componentRef.injector.get(ChangeDetectorRef).markForCheck();
		fixture.detectChanges();
	}

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				ModalCandidateSelectorDisabledComponent,
				ConditionallyDescribedByDirective,
				MockPipe(TranslatePipe, (value) => value),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(ModalCandidateSelectorDisabledComponent);
		component = fixture.componentInstance;
		fixture.componentRef.setInput('isEligible', false);
		fixture.componentRef.setInput('isSelectedOnCurrentPosition', false);
		fixture.componentRef.setInput('hasReachedMaximumAccumulation', false);
		fixture.componentRef.setInput('maximumAccumulation', 1);
		detectChanges();
	});

	function getButton() {
		return fixture.debugElement.query(By.css('button'));
	}

	function getMessage() {
		return fixture.debugElement.query(By.css('p'));
	}

	it('should create the component', () => {
		expect(component).toBeTruthy();
	});

	it('should render a disabled button', () => {
		expect(getButton().nativeElement.disabled).toBe(true);
	});

	it('should display "not eligible" message when isEligible is false', () => {
		fixture.componentRef.setInput('isEligible', false);

		detectChanges();

		expect(getMessage().nativeElement.textContent.trim()).toBe(
			'candidateselection.candidateresult.noteligible',
		);
	});

	it('should display "already selected on position" when isSelectedOnCurrentPosition is true', () => {
		fixture.componentRef.setInput('isEligible', true);
		fixture.componentRef.setInput('isSelectedOnCurrentPosition', true);

		detectChanges();

		expect(getMessage().nativeElement.textContent.trim()).toBe(
			'candidateselection.candidateresult.alreadyselectedonposition',
		);
	});

	it('should display "maximum accumulation reached" message when multiple accumulation is possible and maximum accumulation is reached', () => {
		fixture.componentRef.setInput('isEligible', true);
		fixture.componentRef.setInput('isSelectedOnCurrentPosition', false);
		fixture.componentRef.setInput('hasReachedMaximumAccumulation', true);
		fixture.componentRef.setInput('maximumAccumulation', 2);

		detectChanges();

		expect(getMessage().nativeElement.textContent.trim()).toBe(
			'candidateselection.candidateresult.maximumaccumulationreached',
		);
	});

	it('should display "already selected" message when only one accumulation is possible and maximum accumulation is reached', () => {
		fixture.componentRef.setInput('isEligible', true);
		fixture.componentRef.setInput('isSelectedOnCurrentPosition', false);
		fixture.componentRef.setInput('hasReachedMaximumAccumulation', false);
		fixture.componentRef.setInput('maximumAccumulation', 1);

		detectChanges();

		expect(getMessage().nativeElement.textContent.trim()).toBe(
			'candidateselection.candidateresult.alreadyselected',
		);
	});
});
