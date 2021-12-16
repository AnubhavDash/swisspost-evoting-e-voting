/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */

module.exports = (function () {
	'use strict';

	// generate partial choice codes

	// @param options {<Array<ZpGroupElement>} The vote option prime numbers
	// @param encryptionParms {model.EncryptionParms} The encryption parameters and key
	// @param exponent {BigInteger} The exponent

	const generatePartialChoiceCodes = function (
		options,
		encryptionParms,
		exponent
	) {
		return options.map(function (o) {
			return o.value.modPow(exponent, encryptionParms.p);
		});
	};

	return generatePartialChoiceCodes;
})();
