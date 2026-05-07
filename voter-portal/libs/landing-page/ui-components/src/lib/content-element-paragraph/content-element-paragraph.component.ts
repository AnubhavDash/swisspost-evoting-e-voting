/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import { Component, input } from '@angular/core';
import { ParagraphContentElement } from '@vp/landing-page-utils-types';
import { MarkdownPipe, TranslateTextPipe } from 'e-voting-libraries-ui-kit';

@Component({
	selector: 'vp-content-element-paragraph',
	imports: [TranslateTextPipe, MarkdownPipe],
	templateUrl: './content-element-paragraph.component.html',
})
export class ContentElementParagraphComponent {
	readonly element = input.required<ParagraphContentElement>();
}
