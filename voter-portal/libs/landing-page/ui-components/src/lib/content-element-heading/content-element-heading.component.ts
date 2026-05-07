/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input } from '@angular/core';
import { HeadingContentElement } from '@vp/landing-page-utils-types';
import { DynamicHeadingComponent } from '@vp/shared-ui-components';
import { MarkdownPipe, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-content-element-heading',
	imports: [TranslateTextPipe, DynamicHeadingComponent, MarkdownPipe],
	templateUrl: './content-element-heading.component.html',
})
export class ContentElementHeadingComponent {
	readonly element = input.required<HeadingContentElement>();
}
