/*
 * (c) Copyright 2025 Swiss Post Ltd.
 */
import {Component, inject, Input, OnInit} from '@angular/core';
import {IconComponent} from "@vp/shared-ui-components";
import {TranslateTextPipe} from "e-voting-libraries-ui-kit";
import {LinkContentElement} from "@vp/landing-page-utils-types";
import {LangChangeEvent, TranslateService} from "@ngx-translate/core";
import {NgClass} from "@angular/common";

@Component({
	selector: 'vp-content-element-link',
	imports: [
		NgClass,
		IconComponent,
		TranslateTextPipe
	],
	templateUrl: './content-element-link.component.html',
})
export class ContentElementLinkComponent implements OnInit {
	@Input({required: true}) element!: LinkContentElement;
	@Input({required: false}) primary: boolean = false;
	@Input({required: false}) secondary: boolean = false;
	@Input({required: false}) block: boolean = false;

	private readonly translateService = inject(TranslateService);
	currentLanguage!: string;

	ngOnInit(): void {
		if (!this.element.addLanguageParameter) {
			return;
		}

		if (this.translateService.getCurrentLang() === 'en') {
			this.currentLanguage = this.translateService.getFallbackLang() ?? this.translateService.getLangs()[0];
		} else {
			this.currentLanguage = (this.translateService.getCurrentLang() || this.translateService.getFallbackLang()) ?? this.translateService.getLangs()[0];
		}

		this.translateService.onLangChange.subscribe((event: LangChangeEvent) => {
			this.currentLanguage = event.lang !== 'en' ? event.lang : (this.translateService.getFallbackLang() ?? this.translateService.getLangs()[0]);
		});

	}
}
