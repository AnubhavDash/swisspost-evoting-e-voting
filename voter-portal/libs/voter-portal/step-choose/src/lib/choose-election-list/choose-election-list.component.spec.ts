/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { DestroyRef } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormControl, FormGroup, ReactiveFormsModule } from '@angular/forms';
import { TranslatePipe } from '@ngx-translate/core';
import {
	MockElectionInformation,
	mockTranslateText,
	RandomItem,
} from '@vp/shared-util-testing';
import { AnswerComponent } from '@vp/voter-portal-ui-components';
import { List, TranslateTextPipe } from 'e-voting-libraries-ui-kit';
import { MockComponent, MockPipe, MockProvider } from 'ng-mocks';
import { ChooseElectionComponent } from '../choose-election/choose-election.component';
import { ChooseFormService } from '../choose-form.service';
import { ChooseElectionListComponent } from './choose-election-list.component';
import { ConfigurationService } from '@vp/voter-portal-ui-services';

const MockChooseFormService = {
	createChosenListFormGroup: jest.fn().mockReturnValue(
		new FormGroup({
			listIdentification: new FormControl(),
		}),
	),
};

describe('ChooseElectionListComponent', () => {
	let component: ChooseElectionListComponent;
	let fixture: ComponentFixture<ChooseElectionListComponent>;
	let list: List;

	beforeEach(async () => {
		await TestBed.configureTestingModule({
			declarations: [
				ChooseElectionListComponent,
				MockComponent(AnswerComponent),
				MockPipe(TranslateTextPipe, mockTranslateText),
				MockPipe(TranslatePipe, (value) => value),
			],
			imports: [ReactiveFormsModule],
			providers: [MockProvider(DestroyRef), MockProvider(ConfigurationService)],
		})
			.overrideComponent(ChooseElectionComponent, {
				set: {
					providers: [MockProvider(ChooseFormService, MockChooseFormService)],
				},
			})
			.compileComponents();

		fixture = TestBed.createComponent(ChooseElectionListComponent);
		component = fixture.componentInstance;

		const electionInformation = MockElectionInformation({ hasLists: true });
		fixture.componentRef.setInput('electionInformation', electionInformation);
		fixture.componentRef.setInput('chosenCandidateCount', 1);
		list = RandomItem(electionInformation.lists);

		fixture.detectChanges();
	});

	it('should create', () => {
		expect(component).toBeTruthy();
	});

	it('should set listIdentification when selectList is called', () => {
		component.selectList(list);

		expect(
			component.chosenListFormGroup.controls.listIdentification.value,
		).toBe(list.listIdentification);
	});

	it('should reset chosenListAnswer when unselectList is called', () => {
		component.selectList(list);
		component.unselectList();

		expect(
			component.chosenListFormGroup.controls.listIdentification.value,
		).toBe(component.electionInformation().emptyList.listIdentification);
	});

	it('should update chosenList when listIdentification value changes', () => {
		component.chosenListFormGroup.controls.listIdentification.setValue(
			list.listIdentification,
		);
		expect(component.chosenList).toEqual(list);

		component.chosenListFormGroup.controls.listIdentification.setValue(
			component.electionInformation().emptyList.listIdentification,
		);
		expect(component.chosenList).toBeUndefined();
	});
});
