package com.hrms.backend.common.exception;

public class MailDeliveryException extends RuntimeException {

	public MailDeliveryException(String message) {
		super(message);
	}

	public MailDeliveryException(String message, Throwable cause) {
		super(message, cause);
	}
}
