/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
/* global require */
/* global OV */

const {ImmutableBigInteger} = require('crypto-primitives-ts/lib/cjs/immutable_big_integer');
const {GqGroup} = require('crypto-primitives-ts/lib/cjs/math/gq_group');
const {ZqGroup} = require('crypto-primitives-ts/lib/cjs/math/zq_group');
const {ZqElement} = require('crypto-primitives-ts/lib/cjs/math/zq_element');
const {checkNotNull} = require("crypto-primitives-ts/lib/cjs/validation/preconditions");

module.exports = (function () {
	'use strict';

	const XMLHttpRequest = XMLHttpRequest || require('xhr2');
	const Q = require('q');
	const config = require('./config.js');
	const session = require('./session.js');
	const codec = require('cryptolib-js/src/codec');

	const createConfirmRequest = function (ballotCastingKey) {

		// generate confirmation key

		// prepare the context
		const serialized_p = checkNotNull(session('encParams').serializedP);
		const serialized_q = checkNotNull(session('encParams').serializedQ);
		const serialized_g = checkNotNull(session('encParams').serializedG);
		const p = ImmutableBigInteger.fromString(serialized_p);
		const q = ImmutableBigInteger.fromString(serialized_q);
		const g = ImmutableBigInteger.fromString(serialized_g);
		const encryptionParameters = new GqGroup(p, q, g);

		const verificationCardSecretKey = ZqElement.create(
			ImmutableBigInteger.fromString(session('verificationCardSecret').toString()),
			ZqGroup.sameOrderAs(encryptionParameters)
		);

		const confirmationKey = OV.createConfirmMessage(
			ballotCastingKey,
			verificationCardSecretKey,
			encryptionParameters
		);

		// encode the confirmation key in base 64
		const encodedConfirmationKey = codec.base64Encode(confirmationKey.value.toString());

		// sign the confirmation key with the credential ID signing secret key

		const dataToSign = [
			encodedConfirmationKey,
			session('authenticationToken').signature,
			session('votingCardId'),
			config('electionEventId'),
		];
		const confirmationKeySignature = OV.signData(
			dataToSign,
			session('credentials').voterPrivateKey,
		);

		// prepare and return request

		return {
			credentialId: session('credentials').credentialId,
			confirmationMessage: {
				confirmationKey: encodedConfirmationKey,
				signature: confirmationKeySignature,
			},
			certificate: session('credentials').certificate,
		};
	};

	const JSONparse = function (response) {
		let ret;
		try {
			ret = JSON.parse(response);
		} catch (ignore) {
			ret = {
				error: response,
			};
		}
		return ret;
	};

	const processConfirmResponse = function (confirmResponse) {
		return OV.parseCastResponse(
			confirmResponse,
			session('credentials').certificate,
			session('certificates')['authenticationTokenSignerCert'],
			session('ballotBoxCert'),
			session('votingCardId'),
			config('electionEventId'),
			session('verificationCardId'),
		);
	};

	// generate the confirmation request and send it to the voting server

	const confirmVote = function (ballotCastingKey) {
		const deferred = Q.defer();

		const reqData = createConfirmRequest(ballotCastingKey);

		// send confirmation

		const endpoint = config('endpoints.confirmations')
			.replace('{tenantId}', config('tenantId'))
			.replace('{electionEventId}', config('electionEventId'))
			.replace('{votingCardId}', session('votingCardId'));

		const xhr = new XMLHttpRequest();
		xhr.open('POST', config('host') + endpoint);
		xhr.onreadystatechange = function () {
			let response;

			if (xhr.readyState === 4) {
				if (xhr.status === 200) {
					response = JSONparse(this.responseText);
					if (response.valid) {
						let result;
						try {
							result = processConfirmResponse(response);
							deferred.resolve(result);
						} catch (e) {
							deferred.reject(e.message);
						}
					} else {
						if (response.validationError) {
							deferred.reject(response);
						} else {
							deferred.reject('invalid vote');
						}
					}
				} else {
					const resp = this.responseText ? JSONparse(this.responseText) : null;
					if (resp && resp.validationError) {
						deferred.reject(resp);
					} else {
						deferred.reject(xhr.status);
					}
				}
			}
		};
		xhr.onerror = function () {
			try {
				deferred.reject(xhr.status);
			} catch (e) {
				//This block is intentionally left blank
			}
		};
		xhr.setRequestHeader('Accept', 'application/json');
		xhr.setRequestHeader('Content-Type', 'application/json;charset=UTF-8');
		xhr.setRequestHeader(
			'authenticationToken',
			JSON.stringify(session('authenticationToken')),
		);
		xhr.send(JSON.stringify(reqData));

		return deferred.promise;
	};

	return {
		confirmVote: confirmVote,
		createConfirmRequest: createConfirmRequest,
		processConfirmResponse: processConfirmResponse,
	};
})();
