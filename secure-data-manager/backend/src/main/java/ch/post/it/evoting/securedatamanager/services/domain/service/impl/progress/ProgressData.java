/*
 * (c) Copyright 2021 Swiss Post Ltd.
 */
package ch.post.it.evoting.securedatamanager.services.domain.service.impl.progress;

import java.util.concurrent.CompletableFuture;

public class ProgressData<T> {
	private final CompletableFuture<T> future;
	private T progressStatus;

	ProgressData(CompletableFuture<T> future, T progressStatus) {
		this.future = future;
		this.progressStatus = progressStatus;
	}

	public CompletableFuture<T> getFuture() {
		return future;
	}

	public T getProgressStatus() {
		return progressStatus;
	}

	public void setProgressStatus(T status) {
		this.progressStatus = status;
	}
}
