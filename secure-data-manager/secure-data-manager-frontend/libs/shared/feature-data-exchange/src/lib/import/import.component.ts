/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { TranslateModule } from '@ngx-translate/core';
import { ProgressComponent } from '@sdm/shared-feature-progress';
import {
    NextButtonComponent,
    PageActionsComponent,
    PageTitleComponent,
} from '@sdm/shared-ui-components';
import { environment } from '@sdm/shared-ui-config';
import { WorkflowStateService } from '@sdm/shared-ui-services';
import { WorkflowState, WorkflowStatus, WorkflowStep } from '@sdm/shared-util-types';
import { of, switchMap } from 'rxjs';
import { DataExchangeService } from '../data-exchange.service';

@Component({
    selector: 'sdm-import',
    standalone: true,
    imports: [
        CommonModule,
        FormsModule,
        TranslateModule,
        PageActionsComponent,
        ProgressComponent,
        NextButtonComponent,
        PageTitleComponent,
    ],
    changeDetection: ChangeDetectionStrategy.Eager,
    templateUrl: './import.component.html',
})
export class ImportComponent {
    exchangeIndex = '';
    sdmZipToUpload: File[] = [];
    forceProgress = false;
    importedBallotBoxes = 0;
    expectedBallotBoxes = 0;

    private readonly workflowStates = inject(WorkflowStateService);

    constructor(
        private readonly dataExchangeService: DataExchangeService,
        private readonly route: ActivatedRoute,
    ) {
        this.exchangeIndex = this.route.snapshot.data['exchangeIndex'];

        const step = this.route.snapshot.data['workflowStep'];
        if (!step || !environment.workflowEnabled) return;

        this.workflowStates
            .get(step)
            .pipe(
                switchMap(state =>
                    state.status === WorkflowStatus.Complete
                        ? this.workflowStates.getSnapshot()
                        : of([]),
                ),
                takeUntilDestroyed(),
            )
            .subscribe(states => this.countBallotBoxes(states));
    }

    get isPartiallyImported(): boolean {
        return !this.forceProgress && this.importedBallotBoxes < this.expectedBallotBoxes;
    }

    onFileSelected(event: Event) {
        const target = event.target as HTMLInputElement;
        if (target.files && target.files.length > 0) {
            const file = target.files[0];
            this.sdmZipToUpload = [file];
            // Reset the value in case of selecting the same file again (so onChange is triggered).
            target.value = '';
            this.import();
        }
    }

    import() {
        this.forceProgress = true;
        this.dataExchangeService
            .import(this.sdmZipToUpload[0], this.exchangeIndex)
            .subscribe(_ => (this.forceProgress = false));
    }

    private countBallotBoxes(states: WorkflowState[]) {
        const ballotBoxStates = states.filter(
            state => state.step === WorkflowStep.DecryptBallotBox,
        );

        this.expectedBallotBoxes = ballotBoxStates.length;
        this.importedBallotBoxes = ballotBoxStates.filter(
            state => state.status !== WorkflowStatus.Idle,
        ).length;
    }
}
