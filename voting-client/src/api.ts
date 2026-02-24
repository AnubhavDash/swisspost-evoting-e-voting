/*
 * (c) Copyright 2026 Swiss Post Ltd.
 */

import {WorkerWrapper} from "./worker-wrapper";
import {SendVoteResponse} from "./domain/send-vote.types";
import {ConfirmVoteResponse} from "./domain/confirm-vote.types";
import {AuthenticateVoterResponse} from "./domain/authenticate-voter.types";
import {VoterPortalConfig} from "./domain/configure-voter-portal.types";
import {VoterAnswers} from "e-voting-libraries-ui-kit";

/**
 * Provides an API to the Voter-Portal to communicate with the Voting-Server for all the voting phases described in the protocol.
 */

// Expose the OvApi object on the global window object
export class OnlineVotingApi {
	private static readonly workerWrapper: WorkerWrapper = WorkerWrapper.getInstance();

	/**
	 * Authenticates the voter to the Voting-Server.
	 *
	 * @param {string} electionEventId - the related election event identifier.
	 * @param {string} startVotingKey - the start voting key of a voter.
	 * @param {string} [extendedAuthenticationFactorValue] - the extended authentication factor, such as a year of birth OR date of birth (optional).
	 * @returns {Promise<AuthenticateVoterResponse>} the authenticateVoter response.
	 */
	static authenticateVoter(electionEventId: string, startVotingKey: string, extendedAuthenticationFactorValue?: string): Promise<AuthenticateVoterResponse> {
		// @ts-ignore
		return this.workerWrapper.invoke("authenticateVoter", electionEventId, startVotingKey, extendedAuthenticationFactorValue);
	}

	/**
	 * Sends the vote to the Voting-Server.
	 *
	 * @param {VoterAnswers} voterAnswers - the voter's answers.
	 * @returns {Promise<SendVoteResponse>} - the sendVote response.
	 */
	static sendVote(voterAnswers: VoterAnswers): Promise<SendVoteResponse> {
		// @ts-ignore
		return this.workerWrapper.invoke("sendVote", voterAnswers);
	}

	/**
	 * Confirms the vote to the Voting-Server.
	 *
	 * @param {string} ballotCastingKey - the 'ballot casting key'.
	 * @returns {Promise<ConfirmVoteResponse>} - the confirmVote response.
	 */
	static confirmVote(ballotCastingKey: string): Promise<ConfirmVoteResponse> {
		// @ts-ignore
		return this.workerWrapper.invoke("confirmVote", ballotCastingKey);
	}

	/**
	 * Checks the browser compatibility	with the voting system.
	 *
	 * @returns {Promise<boolean>} - the compatibility flag.
	 */
	static isBrowserCompatible(): Promise<boolean> {
		// @ts-ignore
		return this.workerWrapper.invoke("isBrowserCompatible");
	}

	/**
	 * Gets the Voter Portal configuration.
	 * Handles the eGov token redirect flow:
	 * - On first access (no token/eGovRequestId): fetches config, generates eGovRequestId, stores in localStorage, redirects to Guichet Unique.
	 * - On return from GU (token+eGovRequestId present): validates eGovRequestId against localStorage, stores token in sessionStorage, fetches config normally.
	 *
	 * @param {string} electionEventId - the election event id.
	 * @param {string} [eGovRequestId] - the eGov request ID returned from the Guichet Unique (optional).
	 * @param {string} [eGovToken] - the eGov token received from the Guichet Unique (optional).
	 * @returns {Promise<VoterPortalConfig>} - the configuration.
	 */
	static async configureVoterPortal(electionEventId: string, eGovRequestId?: string, eGovToken?: string): Promise<VoterPortalConfig> {
		// Return from eGov Portal: validate the eGovRequestId against localStorage
		if (eGovToken && eGovRequestId) {
			this.validateEGovRequestID(eGovRequestId);
			// @ts-ignore
			return await this.workerWrapper.invoke("configureVoterPortal", electionEventId, eGovToken);
		}

		// Get config from server via worker
		// @ts-ignore
		const config: VoterPortalConfig = await this.workerWrapper.invoke("configureVoterPortal", electionEventId);

		// First access with eGovToken authentication factor type: generate eGovRequestId and redirect to eGov portal.
		if (config.extendedAuthenticationFactorType === 'eGovToken' && !eGovToken && config.eGovTokenRedirectUrl) {
			const generatedEGovRequestId = crypto.randomUUID();

			localStorage.setItem('eGov_pendingRequestId', generatedEGovRequestId);

			const redirectUrl = new URL(config.eGovTokenRedirectUrl);
			redirectUrl.searchParams.set('eGovRequestId', generatedEGovRequestId);
			window.location.href = redirectUrl.toString();

			// Return a never-resolving promise since the page is redirecting
			return new Promise(() => {});
		}

		return config;
	}

	/**
	 * Clears all data from the session service.
	 */
	static cleanSessionService(): void {
		// @ts-ignore
		this.workerWrapper.invoke("cleanSessionService");
	}

	/**
	 * Validates the eGovRequestId against the pending authentication stored in localStorage.
	 * On success, removes the pending authentication from localStorage.
	 */
	private static validateEGovRequestID(eGovRequestId: string): void {
		const storedEGovRequestID = localStorage.getItem('eGov_pendingRequestId');
		if (!storedEGovRequestID) {
			throw new Error('No pending eGovRequestId found.');
		}

		if (storedEGovRequestID !== eGovRequestId) {
			throw new Error('eGovRequestId does not match the pending authentication.');
		}

		localStorage.removeItem('eGov_pendingRequestId');
	}

}

(window as any).OvApi = OnlineVotingApi;
