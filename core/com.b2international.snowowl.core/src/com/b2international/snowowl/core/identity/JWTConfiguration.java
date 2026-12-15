/*
 * Copyright 2022-2026 B2i Healthcare, https://b2ihealthcare.com
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.b2international.snowowl.core.identity;

/**
 * @since 8.8.0
 */
public class JWTConfiguration {

	// XXX do NOT set or validate any of the following fields, these are checked runtime depending on what is configured
	// JWT configuration
	private String issuer;
	private String audience;
	private String jws;
	private String secret;
	private String signingKey;
	private String verificationKey;
	
	// default claim settings that are usually found in tokens
	private String userIdClaimProperty = "sub";
	private String permissionsClaimProperty = "permissions";
	
	public String getIssuer() {
		return issuer;
	}
	
	public String getAudience() {
		return audience;
	}
	
	public String getUserIdClaimProperty() {
		return userIdClaimProperty;
	}

	public String getJws() {
		return jws;
	}
	
	public String getPermissionsClaimProperty() {
		return permissionsClaimProperty;
	}
	
	public String getSecret() {
		return secret;
	}
	
	public String getSigningKey() {
		return signingKey;
	}
	
	public String getVerificationKey() {
		return verificationKey;
	}
	
	public void setUserIdClaimProperty(String userIdClaimProperty) {
		this.userIdClaimProperty = userIdClaimProperty;
	}
	
	/*
	 * XXX: Setter retained for backwards compatibility (IdentityConfiguration is a
	 * subclass of JWTConfiguration and we supported JWT-related properties on the
	 * top level of the identity section in earlier versions of Snow Owl)
	 */
	@Deprecated
	public void setEmailClaimProperty(String emailClaimProperty) {
		this.userIdClaimProperty = emailClaimProperty;
	}
	
	public void setIssuer(String issuer) {
		this.issuer = issuer;
	}

	public void setAudience(String audience) {
		this.audience = audience;
	}
	
	public void setJws(String jws) {
		this.jws = jws;
	}
	
	public void setPermissionsClaimProperty(String permissionsClaimProperty) {
		this.permissionsClaimProperty = permissionsClaimProperty;
	}
	
	public void setSecret(String secret) {
		this.secret = secret;
	}
	
	public void setSigningKey(String signingKey) {
		this.signingKey = signingKey;
	}
	
	public void setVerificationKey(String verificationKey) {
		this.verificationKey = verificationKey;
	}

}
