/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */
import {inject} from '@angular/core';
import {ActivatedRouteSnapshot, Router, UrlTree} from '@angular/router';

const UUID_REGEX = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$/i;
const EGOV_TOKEN_REGEX = /^[a-zA-Z0-9]{32}$/;

export const isEGovParamsValid = (route: ActivatedRouteSnapshot): boolean | UrlTree => {
	const router = inject(Router);

	const eGovRequestId = route.paramMap.get('eGovRequestId');
	const eGovToken = route.paramMap.get('eGovToken');

	if (UUID_REGEX.test(eGovRequestId ?? '') && EGOV_TOKEN_REGEX.test(eGovToken ?? '')) {
		return true;
	}

	return router.createUrlTree(['page-not-found']);
};
