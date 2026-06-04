/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectorRef } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockElectionInformation, RandomItem } from '@vp/shared-util-testing';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe } from 'ng-mocks';
import { ModalCandidateSelectorComponent } from './modal-candidate-selector.component';

describe('ModalCandidateSelectorComponent', () => {
	let component: ModalCandidateSelectorComponent;
	let fixture: ComponentFixture<ModalCandidateSelectorComponent>;

	function detectChanges() {
		fixture.componentRef.injector.get(ChangeDetectorRef).markForCheck();
		fixture.detectChanges();
	}

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			imports: [
				ModalCandidateSelectorComponent,
				MockPipe(TranslateTextPipe, (v) => (typeof v === 'string' ? v : '')),
				MockPipe(TranslatePipe, (v) => v),
				MockComponent(IconComponent),
			],
		}).compileComponents();

		fixture = TestBed.createComponent(ModalCandidateSelectorComponent);
		component = fixture.componentInstance;

		const electionInformation = MockElectionInformation({
			minimumCandidateAccumulation: 2,
		});
		fixture.componentRef.setInput('electionInformation', electionInformation);
		fixture.componentRef.setInput(
			'candidate',
			RandomItem(electionInformation.candidates),
		);
		fixture.componentRef.setInput('accumulationCount', 0);
		fixture.componentRef.setInput('allowedCandidateIds', undefined);
		fixture.componentRef.setInput('isSelectionFull', false);

		detectChanges();
	});

	function getCheckbox(): HTMLInputElement {
		return fixture.debugElement.query(By.css('input[type=checkbox]'))
			.nativeElement;
	}

	it('should create the component', () => {
		expect(component).toBeTruthy();
	});

	it('should compute isEligible based on allowedCandidateIds', () => {
		fixture.componentRef.setInput('allowedCandidateIds', undefined);
		detectChanges();
		expect(component.isEligible()).toBe(true);

		fixture.componentRef.setInput(
			'allowedCandidateIds',
			new Set([component.candidate().candidateIdentification]),
		);
		detectChanges();
		expect(component.isEligible()).toBe(true);

		fixture.componentRef.setInput('allowedCandidateIds', new Set(['other-id']));
		detectChanges();
		expect(component.isEligible()).toBe(false);
	});

	it('should render an enabled checkbox when the candidate is eligible and selection is not full', () => {
		fixture.componentRef.setInput('allowedCandidateIds', undefined);
		fixture.componentRef.setInput('accumulationCount', 0);
		fixture.componentRef.setInput('isSelectionFull', false);

		detectChanges();

		expect(getCheckbox().disabled).toBe(false);
	});

	it('should render a disabled checkbox when the candidate is not eligible', () => {
		fixture.componentRef.setInput('allowedCandidateIds', new Set(['other-id']));

		detectChanges();

		expect(getCheckbox().disabled).toBe(true);
	});

	it('should render an enabled checked checkbox when the candidate is selected on the current position', () => {
		fixture.componentRef.setInput('allowedCandidateIds', undefined);
		fixture.componentRef.setInput('accumulationCount', 1);

		detectChanges();

		expect(getCheckbox().disabled).toBe(false);
		expect(getCheckbox().checked).toBe(true);
	});

	it('should render a disabled checkbox when selection is full and candidate is not selected on the current position', () => {
		fixture.componentRef.setInput('allowedCandidateIds', undefined);
		fixture.componentRef.setInput('isSelectionFull', true);
		fixture.componentRef.setInput('accumulationCount', 0);

		detectChanges();

		expect(getCheckbox().disabled).toBe(true);
	});

	it('should emit selectedChange when an enabled checkbox is clicked', () => {
		fixture.componentRef.setInput('allowedCandidateIds', undefined);
		fixture.componentRef.setInput('accumulationCount', 0);
		fixture.componentRef.setInput('isSelectionFull', false);
		detectChanges();

		const emitSpy = jest.spyOn(component.selectedChange, 'emit');
		getCheckbox().click();

		expect(emitSpy).toHaveBeenCalled();
	});
});
