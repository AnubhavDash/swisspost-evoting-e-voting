/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { ChangeDetectorRef } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import {
	MockElectionInformation,
	RandomBetween,
	RandomInt,
	RandomItem,
} from '@vp/shared-util-testing';
import { getAccumulation, isEligible } from '@vp/voter-portal-util-helpers';
import { TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockPipe } from 'ng-mocks';
import { ModalCandidateSelectorComponent } from './modal-candidate-selector.component';
import { TranslatePipe } from '@ngx-translate/core';
import { IconComponent } from '@vp/shared-ui-components';
import { MockComponent } from 'ng-mocks';

jest.mock('@vp/voter-portal-util-helpers', () => ({
	getAccumulation: jest.fn(),
	isEligible: jest.fn(),
}));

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
		fixture.componentRef.setInput('isSelected', false);
		fixture.componentRef.setInput(
			'candidatesChosenInCurrentElection',
			electionInformation.candidates.map((candidate) => {
				return {
					candidateIdentification: RandomBetween(
						candidate.candidateIdentification,
						null,
					),
				};
			}),
		);
		fixture.componentRef.setInput(
			'candidatesChosenInPrimaryElection',
			undefined,
		);

		detectChanges();
	});

	function getCheckbox(): HTMLInputElement {
		return fixture.debugElement.query(By.css('input[type=checkbox]'))
			.nativeElement;
	}

	it('should create the component', () => {
		expect(component).toBeTruthy();
	});

	it('should initialize with correct eligibility and accumulation', () => {
		const randomBoolean = RandomBetween(true, false);
		const randomNumber = RandomInt();
		(isEligible as jest.Mock).mockReturnValue(randomBoolean);
		(getAccumulation as jest.Mock).mockReturnValue(randomNumber);

		component.ngAfterContentInit();

		expect(component.isEligible).toBe(randomBoolean);
		expect(component.candidateAccumulation).toBe(randomNumber);
	});

	it('should render an enabled checkbox when the candidate is eligible and selection is not full', () => {
		component.isEligible = true;
		fixture.componentRef.setInput('isSelected', false);
		fixture.componentRef.setInput('isSelectionFull', false);

		detectChanges();

		expect(getCheckbox().disabled).toBe(false);
	});

	it('should render a disabled checkbox when the candidate is not eligible', () => {
		component.isEligible = false;

		detectChanges();

		expect(getCheckbox().disabled).toBe(true);
	});

	it('should render an enabled checked checkbox when the candidate is selected on the current position', () => {
		component.isEligible = true;
		fixture.componentRef.setInput('isSelected', true);

		detectChanges();

		expect(getCheckbox().disabled).toBe(false);
		expect(getCheckbox().checked).toBe(true);
	});

	it('should render a disabled checkbox when selection is full and candidate is not selected on the current position', () => {
		component.isEligible = true;
		fixture.componentRef.setInput('isSelectionFull', true);
		fixture.componentRef.setInput('isSelected', false);

		detectChanges();

		expect(getCheckbox().disabled).toBe(true);
	});

	it('should emit selectedChange when an enabled checkbox is clicked', () => {
		component.isEligible = true;
		fixture.componentRef.setInput('isSelected', false);
		fixture.componentRef.setInput('isSelectionFull', false);
		detectChanges();

		const emitSpy = jest.spyOn(component.selectedChange, 'emit');
		getCheckbox().click();

		expect(emitSpy).toHaveBeenCalled();
	});
});
