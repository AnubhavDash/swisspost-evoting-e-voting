/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
const {ZqGroup} = require("crypto-primitives-ts/lib/cjs/math/zq_group");
const {ZqElement} = require("crypto-primitives-ts/lib/cjs/math/zq_element");
const {GqGroup} = require("crypto-primitives-ts/lib/cjs/math/gq_group");
const {ImmutableBigInteger} = require("crypto-primitives-ts/lib/cjs/immutable_big_integer");

/* global OV */
/* jshint maxlen: 6666 */

describe('Create confirm message', function () {

	const testData = require('./mocks/testdata.json');
	const encryptionParams = OV.parseEncryptionParams(testData.authResponse);

	const p = ImmutableBigInteger.fromString(encryptionParams.serializedP);
	const q = ImmutableBigInteger.fromString(encryptionParams.serializedQ);
	const g = ImmutableBigInteger.fromString(encryptionParams.serializedG);
	const encryptionParameters = new GqGroup(p, q, g);

	const verificationCardSecretKey = ZqElement.create(
		ImmutableBigInteger.fromString('34987025184313239'),
		ZqGroup.sameOrderAs(encryptionParameters)
	);


	it('should generate a confirmation key', function () {
		const confirmationKey = OV.createConfirmMessage(
			'123456789',
			verificationCardSecretKey,
			encryptionParameters
		);

		expect(confirmationKey.value.toString()).toBe('59390142076981434342585391090509767137665109712304817917228798204774314663266960087761888570' +
			'91091745411122886393333898474270798730538295870314942401039016429140137363488664928691965277187050199548753591445630850531328945508205' +
			'41647298100899826419831494825174294794175308797181401111793662469066963549928869767188993493317505597922194781235050947586457789050617' +
			'43788053936279769338966213802380286889554544739938476902612867399196111355070261807545498815020835365536920109695019269123631017485570' +
			'23149593299403920415670918208680265736633571520984518271571211623919510023161867866485097185541616171319464802409865384070');
	});

	describe('should fail with', function () {

		it('a shorter ballot casting key', function () {
			expect(function () {
				OV.createConfirmMessage(
					'12345678',
					verificationCardSecretKey,
					encryptionParameters
				)
			}).toThrow();
		});

		it('a longer ballot casting key', function () {
			expect(function () {
				OV.createConfirmMessage(
					'1234567890',
					verificationCardSecretKey,
					encryptionParams
				)
			}).toThrow();
		});

		it('a zero ballot casting key', function () {
			expect(function () {
				OV.createConfirmMessage(
					'000000000',
					verificationCardSecretKey,
					encryptionParams
				)
			}).toThrow(new Error("The ballot casting key must contain one non-zero element"));
		});

		it('a non-numeric ballot casting key', function () {
			expect(function () {
				OV.createConfirmMessage(
					'1A3456789',
					verificationCardSecretKey,
					encryptionParams
				)
			}).toThrow(new Error("The ballot casting key must be a numeric value"));
		});


		it('a space starting ballot casting key', function () {
			expect(function () {
				OV.createConfirmMessage(
					' 23456789',
					verificationCardSecretKey,
					encryptionParams
				)
			}).toThrow(new Error("The ballot casting key must be a numeric value"));
		});

		it('a space ending ballot casting key', function () {
			expect(function () {
				OV.createConfirmMessage(
					'12345678 ',
					verificationCardSecretKey,
					encryptionParams
				)
			}).toThrow(new Error("The ballot casting key must be a numeric value"));
		});

		it('a null ballot casting key', function () {
			expect(function () {
				OV.createConfirmMessage(
					null,
					verificationCardSecretKey,
					encryptionParams
				)
			}).toThrow();
		});

		it('a null verification card secret key', function () {
			expect(function () {
				OV.createConfirmMessage(
					'123456789',
					null,
					encryptionParams
				)
			}).toThrow();
		});

		it('a null encryption params', function () {
			expect(function () {
				OV.createConfirmMessage(
					'123456789',
					verificationCardSecretKey,
					null
				)
			}).toThrow();
		});
	});

});


