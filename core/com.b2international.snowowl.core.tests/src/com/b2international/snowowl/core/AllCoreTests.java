/*
 * Copyright 2018-2026 B2i Healthcare, https://b2ihealthcare.com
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
package com.b2international.snowowl.core;

import org.junit.runner.RunWith;
import org.junit.runners.Suite;
import org.junit.runners.Suite.SuiteClasses;

import com.b2international.snowowl.core.attachments.AttachmentRegistryTest;
import com.b2international.snowowl.core.codesystem.CodeSystemTest;
import com.b2international.snowowl.core.context.TerminologyResourceRequestTest;
import com.b2international.snowowl.core.domain.ReindexQuerySerializationTest;
import com.b2international.snowowl.core.ecl.EclEvaluationRequestTest;
import com.b2international.snowowl.core.ecl.EclRewriterTest;
import com.b2international.snowowl.core.events.NotificationsTest;
import com.b2international.snowowl.core.events.util.PromiseTest;
import com.b2international.snowowl.core.events.util.RequestTest;
import com.b2international.snowowl.core.identity.IdentityProviderConfigurationTest;
import com.b2international.snowowl.core.identity.JWTConfigurationTest;
import com.b2international.snowowl.core.identity.PermissionTest;
import com.b2international.snowowl.core.info.RepositoryInfoSerializationTest;
import com.b2international.snowowl.core.info.ServerInfoSerializationTest;
import com.b2international.snowowl.core.jobs.JobRequestsTest;
import com.b2international.snowowl.core.locks.DatastoreLockTests;
import com.b2international.snowowl.core.locks.LockIndexTests;
import com.b2international.snowowl.core.merge.MergeConflictSerializationTest;
import com.b2international.snowowl.core.monitoring.ConsoleProgressMonitorTest;
import com.b2international.snowowl.core.request.ExpandParserTest;
import com.b2international.snowowl.core.request.SearchResourceRequestTest;
import com.b2international.snowowl.core.request.SortParserTest;
import com.b2international.snowowl.core.request.io.ImportResponseSerializationTest;
import com.b2international.snowowl.core.request.search.TermFilterTest;
import com.b2international.snowowl.core.request.suggest.ConceptSuggestionContextTest;
import com.b2international.snowowl.core.scripts.GroovyScriptEngineTest;
import com.b2international.snowowl.core.taxonomy.SimpleTaxonomyGraphTest;
import com.b2international.snowowl.core.uri.ComponentURITest;
import com.b2international.snowowl.core.uri.DefaultResourceURIPathResolverTest;
import com.b2international.snowowl.core.uri.ResourceURITest;
import com.b2international.snowowl.core.uri.ResourceURIWithQueryTest;
import com.b2international.snowowl.core.validation.ValidationRuleApiTest;
import com.b2international.snowowl.core.validation.ValidationThreadPoolTest;
import com.b2international.snowowl.core.validation.ValidationWhiteListApiTest;
import com.b2international.snowowl.core.validation.issue.ValidationIssueApiTest;

/**
 * @since 7.1
 */
@RunWith(Suite.class)
@SuiteClasses({
	// XXX this JWT configuration test manipulates the global injection context (ApplicationContext), should be executed before any other tests 
	JWTConfigurationTest.class,
	// identity plugin config tests
	IdentityProviderConfigurationTest.class,
	// authorization tests
	PermissionTest.class,
	
	// unit tests
	DependencyTest.class,
	ResourceURITest.class,
	ResourceURIWithQueryTest.class,
	ComponentURITest.class,
	SimpleTaxonomyGraphTest.class,
	EclEvaluationRequestTest.class,
	ConsoleProgressMonitorTest.class,
	NotificationsTest.class,
	PromiseTest.class,
	RequestTest.class,
	AttachmentRegistryTest.class,
	ExpandParserTest.class,
	SortParserTest.class,
	MergeConflictSerializationTest.class,
	ImportResponseSerializationTest.class,
	ValidationThreadPoolTest.class,
	SearchResourceRequestTest.class,
	ConceptSuggestionContextTest.class,
	CodeSystemTest.class,
	GroovyScriptEngineTest.class,
	EclRewriterTest.class,
	RepositoryInfoSerializationTest.class,
	ServerInfoSerializationTest.class,
	ReindexQuerySerializationTest.class,
	DefaultResourceURIPathResolverTest.class,
	TerminologyResourceRequestTest.class,
	
	// medium integration tests
	JobRequestsTest.class,
	DatastoreLockTests.class,
	LockIndexTests.class,
	ValidationIssueApiTest.class,
	ValidationRuleApiTest.class,
	ValidationWhiteListApiTest.class,
	TermFilterTest.class,
})
public class AllCoreTests {
	// Empty class body
}
