/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.config.engine.model.authentication.service;

import ch.post.it.evoting.securedatamanager.config.commons.config.model.authentication.ProvidedChallenges;

public interface ProvidedChallengeSource {

	ProvidedChallenges next();

}
