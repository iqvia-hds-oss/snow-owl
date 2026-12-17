/*
 * Copyright 2026 B2i Healthcare, https://b2ihealthcare.com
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
package com.b2international.snowowl.snomed.core.rest;

import java.net.URI;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.MvcUriComponentsBuilder;

import com.b2international.snowowl.core.rest.AbstractRestService;
import com.b2international.snowowl.core.rest.SnomedApiConfig;
import com.b2international.snowowl.core.rest.job.JobRestService;
import com.b2international.snowowl.snomed.datastore.request.SnomedRequests;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * @since 10.5
 */
@Tag(description="CIS synchronization", name = "cis-sync")
@RestController
@RequestMapping(value = "/cis-sync")
public class SnomedIdentifierSyncService extends AbstractRestService {

	public SnomedIdentifierSyncService() {
		super();
	}
	
	@Operation(
		summary = "Start id sync on all Snomed CT codesystem components",
		description = "CIS synchronization runs as an async job. The call to this method immediately returns with a unique URL "
				+ "pointing to the identifier sync run. The URL can be used to fetch the state of this job or "
				+ "to determine whether it's completed or not."
	)
	@ApiResponses({
		@ApiResponse(responseCode = "201", description = "Created"),
		@ApiResponse(responseCode = "400", description = "Bad Request"),
		@ApiResponse(responseCode = "404", description = "Not Found")
	})
	@RequestMapping(method = RequestMethod.POST)
	@ResponseStatus(value=HttpStatus.CREATED)
	public ResponseEntity<Void> beginSynchronization() {
		
		final String jobId = SnomedRequests.prepareSync()
			.build(SnomedApiConfig.REPOSITORY_ID)
			.runAsJobWithRestart("cis-sync", "Synchronizing SCT ids with the identifier service")
			.execute(getBus())
			.getSync();
		
		final URI jobLocation = MvcUriComponentsBuilder.fromMethodName(JobRestService.class, "getJob", jobId)
				.build()
				.toUri();
		
		return ResponseEntity.created(jobLocation).build();
	}
	
}
