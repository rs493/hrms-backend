package com.hrms.backend.identity.dto;

public class CsrfTokenResponse {

	private String token;

	private String headerName;

	public CsrfTokenResponse() {
	}

	public CsrfTokenResponse(String token, String headerName) {
		this.token = token;
		this.headerName = headerName;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public String getHeaderName() {
		return headerName;
	}

	public void setHeaderName(String headerName) {
		this.headerName = headerName;
	}
}
