/*
 * Copyright 2021-2026 B2i Healthcare, https://b2ihealthcare.com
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.time.InstantSource;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.junit.After;
import org.junit.Test;

import com.auth0.jwt.interfaces.DecodedJWT;
import com.b2international.commons.exceptions.BadRequestException;
import com.b2international.snowowl.core.SnowOwl;
import com.b2international.snowowl.core.identity.jwks.JwksIdentityProviderConfig;
import com.b2international.snowowl.core.plugin.ClassPathScanner;

/**
 * @since 8.1
 */
public class JWTConfigurationTest extends BaseIdentityPluginTest {
	
	private final static InstantSource TIME = InstantSource.tick(InstantSource.system(), Duration.ofSeconds(1));
	
	@After
	public void after() {
	}
	
	@Test
	public void defaultConfig() throws Exception {
		IdentityConfiguration conf = readConfig("default.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf);
		assertThatThrownBy(() -> jwtSupport.generate("test@example.com", Map.of()))
			.isInstanceOf(BadRequestException.class)
			.hasMessage("JWT token signing is not configured.");
		// XXX this token is random generated with dummy data
		assertThatThrownBy(() -> jwtSupport.authJWT("eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJpc3MiOiJTbm93IE93bCIsImlhdCI6MTYzNjk5MTc2OCwiZXhwIjoxNjY4NTI3NzY4LCJhdWQiOiJ3d3cuZXhhbXBsZS5jb20iLCJzdWIiOiJleGFtcGxlQGV4YW1wbGUuY29tIn0.rwrbn_n4tFQQk_DPMetRpQEXRnIPp3OKJsmIDIVdLxE"))
			.isInstanceOf(BadRequestException.class)
			.hasMessage("JWT token verification is not configured.");
	}

	@Test(expected = IllegalArgumentException.class)
	public void hs256_NoIssuer() throws Exception {
		IdentityConfiguration conf = readConfig("hs256_noissuer.yml");
		new IdentityPlugin().initJWT(env, conf);
	}
	
	@Test(expected = IllegalArgumentException.class)
	public void hs256_NoAudience() throws Exception {
		IdentityConfiguration conf = readConfig("hs256_noaudience.yml");
		new IdentityPlugin().initJWT(env, conf);
	}
	
	@Test(expected = SnowOwl.InitializationException.class)
	public void hs256_NoSecret() throws Exception {
		IdentityConfiguration conf = readConfig("hs256_nosecret.yml");
		new IdentityPlugin().initJWT(env, conf);
	}
	
	@Test
	public void hs256() throws Exception {
		IdentityConfiguration conf = readConfig("hs256.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf);
		// generate a key then verify it without errors
		var beforeGenerationTime = TIME.instant();
		String jwt = jwtSupport.generate("test@example.com", Map.of());
		DecodedJWT token = jwtSupport.verify(jwt);
		assertThat(token.getAlgorithm()).isEqualTo("HS256");
		assertThat(token.getExpiresAt()).isEqualTo(beforeGenerationTime.plus(1L, ChronoUnit.DAYS));
	}
	
	@Test
	public void hs256_withExpiresAt() throws Exception {
		IdentityConfiguration conf = readConfig("hs256.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf, TIME);
		// generate a key then verify it without errors
		Instant beforeGenerationTime = TIME.instant();
		String jwt = jwtSupport.generate("test@example.com", Map.of(), "5s");
		DecodedJWT token = jwtSupport.verify(jwt);
		assertThat(token.getAlgorithm()).isEqualTo("HS256");
		assertThat(token.getExpiresAt()).isEqualTo(beforeGenerationTime.plusSeconds(5));
	}
	
	@Test(expected = BadRequestException.class)
	public void hs256_withNegativeExpiresAt() throws Exception {
		IdentityConfiguration conf = readConfig("hs256.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf);
		// generate a key with an invalid expiration value
		jwtSupport.generate("test@example.com", Map.of(), "-5s");
	}
	
	@Test(expected = BadRequestException.class)
	public void hs256_withNullExpiresAt() throws Exception {
		IdentityConfiguration conf = readConfig("hs256.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf);
		// generate a key with an invalid expiration value
		jwtSupport.generate("test@example.com", Map.of(), null);
	}
	
	@Test(expected = BadRequestException.class)
	public void hs256_withEmptyExpiresAt() throws Exception {
		IdentityConfiguration conf = readConfig("hs256.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf);
		// generate a key with an invalid expiration value
		jwtSupport.generate("test@example.com", Map.of(), "");
	}
	
	@Test(expected = IllegalArgumentException.class)
	public void hs512_NoIssuer() throws Exception {
		IdentityConfiguration conf = readConfig("hs512_noissuer.yml");
		new IdentityPlugin().initJWT(env, conf);
	}
	
	@Test(expected = IllegalArgumentException.class)
	public void hs512_NoAudience() throws Exception {
		IdentityConfiguration conf = readConfig("hs512_noaudience.yml");
		new IdentityPlugin().initJWT(env, conf);
	}
	
	@Test(expected = SnowOwl.InitializationException.class)
	public void hs512_NoSecret() throws Exception {
		IdentityConfiguration conf = readConfig("hs512_nosecret.yml");
		new IdentityPlugin().initJWT(env, conf);
	}
	
	@Test
	public void hs512() throws Exception {
		IdentityConfiguration conf = readConfig("hs512.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf);
		// generate a key then verify it without errors
		String jwt = jwtSupport.generate("test@example.com", Map.of());
		DecodedJWT token = jwtSupport.verify(jwt);
		assertThat(token.getAlgorithm()).isEqualTo("HS512");
	}
	
	@Test(expected = SnowOwl.InitializationException.class)
	public void rs256_Nokeys() throws Exception {
		IdentityConfiguration conf = readConfig("rs256_nokeys.yml");
		new IdentityPlugin().initJWT(env, conf);
	}
	
	@Test
	public void rs256() throws Exception {
		// configure support for both signing and verifying
		IdentityConfiguration conf = readConfig("rs256.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf);
		String jwt = jwtSupport.generate("test@example.com", Map.of());
		DecodedJWT token = jwtSupport.verify(jwt);
		assertThat(token.getAlgorithm()).isEqualTo("RS256");
	}
	
	@Test
	public void rs256_customUserIdClaim() throws Exception {
		IdentityConfiguration conf = readConfig("rs256.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf);
		String jwt = jwtSupport.generate("test@example.com", Map.of("http://example.com/userId", "user-id-value"));
		
		JWTConfiguration jwtConfigWithCustomClaim = new JWTConfiguration();
		
		jwtConfigWithCustomClaim.setIssuer(conf.getIssuer());
		jwtConfigWithCustomClaim.setJws(conf.getJws());
		jwtConfigWithCustomClaim.setSecret(conf.getSecret());
		jwtConfigWithCustomClaim.setSigningKey(conf.getSigningKey());
		jwtConfigWithCustomClaim.setVerificationKey(conf.getVerificationKey());
		jwtConfigWithCustomClaim.setPermissionsClaimProperty(conf.getPermissionsClaimProperty());
		
		// Override the default userId claim property
		jwtConfigWithCustomClaim.setUserIdClaimProperty("http://example.com/userId");
		
		// For verification we will use the same JWTSupport instance but this shouldn't cause any issues
		DecodedJWT token = jwtSupport.verify(jwt);
		User user = JWTSupport.toUser(token, jwtConfigWithCustomClaim);
		assertThat(user.getUserId()).isEqualTo("user-id-value");
	}
	
	@Test
	public void rs256_customPermissionsClaim() throws Exception {
		IdentityConfiguration conf = readConfig("rs256.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf);
		String jwt = jwtSupport.generate("test@example.com", Map.of("http://example.com/permissions", List.of("read:snomedct")));
		
		JWTConfiguration jwtConfigWithCustomClaim = new JWTConfiguration();
		
		jwtConfigWithCustomClaim.setIssuer(conf.getIssuer());
		jwtConfigWithCustomClaim.setJws(conf.getJws());
		jwtConfigWithCustomClaim.setSecret(conf.getSecret());
		jwtConfigWithCustomClaim.setSigningKey(conf.getSigningKey());
		jwtConfigWithCustomClaim.setVerificationKey(conf.getVerificationKey());
		jwtConfigWithCustomClaim.setUserIdClaimProperty(conf.getUserIdClaimProperty());
		
		// Override the default permissions claim property
		jwtConfigWithCustomClaim.setPermissionsClaimProperty("http://example.com/permissions");
		
		DecodedJWT token = jwtSupport.verify(jwt);
		User user = JWTSupport.toUser(token, jwtConfigWithCustomClaim);
		assertThat(user.getPermissions()).extracting(Permission::getPermission).containsOnly("read:snomedct");
	}
	
	@Test
	public void rs256_emailClaimProperty_identityConfiguration() throws Exception {
		IdentityConfiguration conf = readConfig("rs256_emailClaimProperty.yml");
		assertThat(conf.getUserIdClaimProperty()).isEqualTo("http://example.com/userId");
	}

	@Test
	public void rs256_emailClaimProperty_jwksIdentityProviderConfig() throws Exception {
		// Deserialization of JwksIdentityProviderConfig needs the ClassPathScanner to be registered
		ClassPathScanner scanner = new ClassPathScanner(JwksIdentityProviderConfig.class.getPackage().getName());
		env.services().registerService(ClassPathScanner.class, scanner);

		IdentityConfiguration conf = readConfig("rs256_emailClaimProperty_jwks.yml");

		JwksIdentityProviderConfig jwksConf = (JwksIdentityProviderConfig) conf.getProviderConfigurations().get(0);
		assertThat(jwksConf.getUserIdClaimProperty()).isEqualTo("http://example.com/userId");
		assertThat(jwksConf.getIssuer()).isEqualTo("RS256-emailClaimProperty-jwks-test");
		assertThat(jwksConf.getAudience()).isEqualTo("RS256-emailClaimProperty-jwks-test-aud");
	}

	@Test
	public void rs256_VerifyOnly_X509() throws Exception {
		// configure support for both signing and verifying first
		IdentityConfiguration conf = readConfig("rs256.yml");
		final JWTSupport jwtSupportRS256 = new IdentityPlugin().initJWT(env, conf);
		// generate a jwt to use for verify only
		String jwt = jwtSupportRS256.generate("test@example.com", Map.of());
		
		// configure the actual verify only config 
		conf = readConfig("rs256_verify_x509.yml");
		final JWTSupport jwtSupportRS256VerifyOnly = new IdentityPlugin().initJWT(env, conf);
		// signing should be disabled
		assertThatThrownBy(() -> jwtSupportRS256VerifyOnly.generate("test@example.com", Map.of()))
			.isInstanceOf(BadRequestException.class)
			.hasMessage("JWT token signing is not configured.");
		// verify should work
		DecodedJWT token = jwtSupportRS256VerifyOnly.verify(jwt);
		assertThat(token.getAlgorithm()).isEqualTo("RS256");
	}
	
	@Test(expected = SnowOwl.InitializationException.class)
	public void rs512_Nokeys() throws Exception {
		IdentityConfiguration conf = readConfig("rs512_nokeys.yml");
		new IdentityPlugin().initJWT(env, conf);
	}
	
	@Test
	public void rs512() throws Exception {
		// configure support for both signing and verifying
		IdentityConfiguration conf = readConfig("rs512.yml");
		JWTSupport jwtSupport = new IdentityPlugin().initJWT(env, conf);
		String jwt = jwtSupport.generate("test@example.com", Map.of());
		DecodedJWT token = jwtSupport.verify(jwt);
		assertThat(token.getAlgorithm()).isEqualTo("RS512");
	}
	
}
