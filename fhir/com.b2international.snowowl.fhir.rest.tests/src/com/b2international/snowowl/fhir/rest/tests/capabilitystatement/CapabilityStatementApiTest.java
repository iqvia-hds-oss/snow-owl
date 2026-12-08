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
package com.b2international.snowowl.fhir.rest.tests.capabilitystatement;

import static com.b2international.snowowl.test.commons.fhir.FhirApiHelpers.APPLICATION_FHIR_JSON_R4;
import static com.b2international.snowowl.test.commons.fhir.FhirApiHelpers.FHIR_ROOT_CONTEXT;
import static com.b2international.snowowl.test.commons.rest.RestExtensions.givenAuthenticatedRequest;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.hasItems;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.CoreMatchers.startsWith;
import static org.hamcrest.core.Every.everyItem;

import org.hl7.fhir.r5.model.CapabilityStatement;
import org.hl7.fhir.r5.model.Enumerations.CapabilityStatementKind;
import org.hl7.fhir.r5.model.OperationDefinition;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;

import com.b2international.snowowl.fhir.rest.tests.FhirRestTest;

/**
 * REST test cases for {@link CapabilityStatement} and the referenced {@link OperationDefinition}s.
 * 
 * @since 8.0.0
 */
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class CapabilityStatementApiTest extends FhirRestTest {
	
	@Test(timeout = 15000)
	public void capabilityStatementTest_4_0() {
		givenAuthenticatedRequest(FHIR_ROOT_CONTEXT)
			.when()
			.accept(APPLICATION_FHIR_JSON_R4)
			.get("metadata")
			.then()
			.assertThat()
			.statusCode(200)
			.body("resourceType", equalTo("CapabilityStatement"))
			.body("url", notNullValue())
			.body("version", notNullValue())
			.body("name", notNullValue())
			.body("title", notNullValue())
			.body("status", notNullValue())
			.body("date", notNullValue())
			.body("description", notNullValue())
			.body("kind", equalTo(CapabilityStatementKind.INSTANCE.toCode()))
			.body("software.name", notNullValue())
			.body("software.version", notNullValue())
			.body("software.releaseDate", notNullValue())
			.body("fhirVersion", equalTo("4.0.1"))
			.body("rest[0]", notNullValue())
			.body("rest[0].resource[0]", notNullValue());
	}
	
	@Test(timeout = 15000)
	public void capabilityStatementTest_5_0_0() {
		
		givenAuthenticatedRequest(FHIR_ROOT_CONTEXT)
			.when().get("metadata")
			.then()
			.assertThat()
			.statusCode(200)
			.body("resourceType", equalTo("CapabilityStatement"))
			.body("url", notNullValue())
			.body("version", notNullValue())
			.body("name", notNullValue())
			.body("title", notNullValue())
			.body("status", notNullValue())
			.body("date", notNullValue())
			.body("description", notNullValue())
			.body("kind", equalTo(CapabilityStatementKind.INSTANCE.toCode()))
			.body("software.name", notNullValue())
			.body("software.version", notNullValue())
			.body("software.releaseDate", notNullValue())
			.body("fhirVersion", equalTo("5.0.0"))
			.body("rest[0]", notNullValue())
			.body("rest[0].resource[0]", notNullValue());
	}
	
	@Test(timeout = 15000)
	public void operationDefinitionTest() {
		givenAuthenticatedRequest(FHIR_ROOT_CONTEXT)
			.when()
			.get("OperationDefinition/CodeSystem-it-lookup")
			.then()
			.assertThat()
			.statusCode(200)
			.body("resourceType", equalTo("OperationDefinition"))
			.body("base", equalTo("http://hl7.org/fhir/OperationDefinition/CodeSystem-lookup"));
	}

	@Test(timeout = 15000)
	public void nonExistentOperationDefinitionTest() {
		givenAuthenticatedRequest(FHIR_ROOT_CONTEXT)
			.when()
			.get("OperationDefinition/CodeSystem-it-invalid")
			.then()
			.assertThat()
			.statusCode(404)
			.body("resourceType", equalTo("OperationOutcome"))
			.body("issue[0].code", equalTo("not-found"));
	}
	
	@Test(timeout = 15000)
	public void versions() {
		givenAuthenticatedRequest(FHIR_ROOT_CONTEXT)
			.when()
			.get("$versions")
			.then()
			.assertThat()
			.statusCode(200)
			.body("resourceType", equalTo("Parameters"))
			.body("parameter.valueCode", hasItems("4.0", "4.3", "5.0", "4.0.1", "4.3.0", "5.0.0"))
			.body("parameter[6].name", equalTo("default"))
			.body("parameter[6].valueCode", equalTo("5.0.0"));
	}
	
	/**
	 * Intentionally running it as x_forwarded as the last test in this class to trigger caching of CapabilityStatement with 
	 * requests without using any of the proxy forwarded headers, as that can result in incorrectly cached URL values for certain parts of the statement
	 */
	@Test
	public void x_forwarded() throws Exception {
		givenAuthenticatedRequest(FHIR_ROOT_CONTEXT)
			.header("X-Forwarded-Proto", "https") // simulate SSL termination somewhere else
			.header("X-Forwarded-Host", "dev.ontology-platform.iqvia.com") // host on a different URL using a proxy
			.header("X-Forwarded-Prefix", "") // empty header should be allowed to clear out the /snowowl prefix, so customers can use /fhir only
			.when().get("metadata")
			.then()
			.assertThat()
			.statusCode(200)
			.body("resourceType", equalTo("CapabilityStatement"))
			.body("url", equalTo("https://dev.ontology-platform.iqvia.com/fhir/metadata"))
			.body("implementation.url", equalTo("https://dev.ontology-platform.iqvia.com/fhir"))
			.body("rest[0].resource.operation.definition.flatten()", everyItem(startsWith("https://dev.ontology-platform.iqvia.com/fhir/OperationDefinition/")));
	}
	
	/**
	 * Using the X-Forwarded-Prefix: / should behave the same as the empty value, clearing the /snowowl context path when needed.
	 */
	@Test
	public void x_forwarded_prefix_forward_slash() throws Exception {
		givenAuthenticatedRequest(FHIR_ROOT_CONTEXT)
			.header("X-Forwarded-Proto", "https") // simulate SSL termination somewhere else
			.header("X-Forwarded-Host", "dev.ontology-platform.iqvia.com") // host on a different URL using a proxy
			.header("X-Forwarded-Prefix", "/") // forward slash value should be allowed to clear out the /snowowl prefix, so customers can use /fhir only
			.header("Forwarded", "")
			.when().get("metadata")
			.then()
			.assertThat()
			.log().all()
			.statusCode(200)
			.body("resourceType", equalTo("CapabilityStatement"))
			.body("url", equalTo("https://dev.ontology-platform.iqvia.com/fhir/metadata"))
			.body("implementation.url", equalTo("https://dev.ontology-platform.iqvia.com/fhir"))
			.body("rest[0].resource.operation.definition.flatten()", everyItem(startsWith("https://dev.ontology-platform.iqvia.com/fhir/OperationDefinition/")));
	}
	
	/**
	 * Clearing out the new RFC 7239 headers and relying on the old spec should not cause an issue
	 */
	@Test
	public void x_forwarded_with_empty_rfc7239_forwarded() throws Exception {
		givenAuthenticatedRequest(FHIR_ROOT_CONTEXT)
			.header("X-Forwarded-Proto", "https") // simulate SSL termination somewhere else
			.header("X-Forwarded-Host", "dev.ontology-platform.iqvia.com") // host on a different URL using a proxy
			.header("X-Forwarded-Prefix", "") // empty header should be allowed to clear out the /snowowl prefix, so customers can use /fhir only
			.header("Forwarded", "")
			.when().get("metadata")
			.then()
			.assertThat()
			.log().all()
			.statusCode(200)
			.body("resourceType", equalTo("CapabilityStatement"))
			.body("url", equalTo("https://dev.ontology-platform.iqvia.com/fhir/metadata"))
			.body("implementation.url", equalTo("https://dev.ontology-platform.iqvia.com/fhir"))
			.body("rest[0].resource.operation.definition.flatten()", everyItem(startsWith("https://dev.ontology-platform.iqvia.com/fhir/OperationDefinition/")));
	}
	
}
