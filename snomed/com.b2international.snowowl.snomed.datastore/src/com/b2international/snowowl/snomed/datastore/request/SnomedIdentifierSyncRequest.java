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
package com.b2international.snowowl.snomed.datastore.request;

import static com.b2international.snowowl.snomed.common.SnomedConstants.Concepts.MODULE_ROOT;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.core.runtime.SubMonitor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.b2international.index.IndexClientFactory;
import com.b2international.snowowl.core.ServiceProvider;
import com.b2international.snowowl.core.authorization.AccessControl;
import com.b2international.snowowl.core.codesystem.CodeSystemRequests;
import com.b2international.snowowl.core.codesystem.CodeSystems;
import com.b2international.snowowl.core.domain.BaseComponent;
import com.b2international.snowowl.core.domain.RepositoryContext;
import com.b2international.snowowl.core.events.Request;
import com.b2international.snowowl.core.identity.Permission;
import com.b2international.snowowl.snomed.common.SnomedTerminologyComponentConstants;
import com.b2international.snowowl.snomed.core.domain.SnomedConcept;
import com.b2international.snowowl.snomed.datastore.index.entry.SnomedDocument;
import com.google.common.collect.Iterables;
import com.google.common.collect.Sets;

/**
 * @since 10.5
 */
final class SnomedIdentifierSyncRequest implements Request<RepositoryContext, Boolean>, AccessControl {
	
	private static final Logger LOG = LoggerFactory.getLogger(SnomedIdentifierSyncRequest.class);
	
	@Override
	public Boolean execute(RepositoryContext context) {
		
		List<String> snomedCodeSystems = getSnomedCodeSystems(context);
		IProgressMonitor monitor = context.monitor();		
		
		try {
			
			SubMonitor subMonitor = SubMonitor.convert(monitor, snomedCodeSystems.size() * 6);
			
			Set<String> releasedIds = Sets.newHashSet();
			Set<String> unreleasedIds = Sets.newHashSet();
			
			List<String> intModuleIds = SnomedRequests.prepareSearchConcept()
					.filterByEcl("<" + MODULE_ROOT)
					.setFields(SnomedDocument.Fields.ID)
					.build("SNOMEDCT")
					.execute(context)
					.stream()
					.map(SnomedConcept::getId)
					.toList();
			
			snomedCodeSystems.forEach( codeSystem -> {
				LOG.info("Processing code system {} ...", codeSystem);
				collectIds(codeSystem, intModuleIds, releasedIds, unreleasedIds, context, subMonitor);
			});
			
			populateCIS(releasedIds, unreleasedIds, context);
			subMonitor.worked(snomedCodeSystems.size() * 3);
			return Boolean.TRUE;
			
		} finally {
			monitor.done();
		}
	}
	
	private void populateCIS(Set<String> publishIds, Set<String> assignIds, ServiceProvider context) {
		
		LOG.info("Publishing ids ...");
		int publishCount = 0;
		for (List<String> ids : Iterables.partition(publishIds, 50_000)) {
			LOG.info("Publishing batch {}", ++publishCount);
			SnomedRequests.identifiers()
				.preparePublish()
				.setComponentIds(ids)
				.buildAsync()
				.execute(context);
		}
		
		LOG.info("Registering ids ...");
		int registerCount = 0;
		for (List<String> ids : Iterables.partition(assignIds, 50_000)) {
			LOG.info("Registering batch {}", ++registerCount);
			SnomedRequests.identifiers()
				.prepareRegister()
				.setComponentIds(ids)
				.buildAsync()
				.execute(context);
		}
		
	}
	
	private void collectIds(String codeSystem, List<String> intModuleIds, 
			Set<String> releasedIds, Set<String> unreleasedIds, ServiceProvider context, SubMonitor subMonitor) {
		
		Set<String> moduleIds = Sets.newHashSet();
	
		if (!codeSystem.equals("SNOMEDCT")) {
			
			SnomedRequests.prepareSearchConcept()
				.filterByEcl("<" + MODULE_ROOT)
				.setFields(SnomedDocument.Fields.ID)
				.build(codeSystem)
				.execute(context)
				.getItems()
				.forEach( c -> { moduleIds.add(c.getId()); } );
			
			moduleIds.removeAll(intModuleIds);
		} else {
			moduleIds.addAll(intModuleIds);
		}
		
		// CONCEPTS
		LOG.info("Processing concept ids..");
		AtomicInteger conceptCount = new AtomicInteger(0);
		SnomedRequests.prepareSearchConcept()
				.setLimit(IndexClientFactory.MAX_PAGE_SIZE)
				.setFields(SnomedDocument.Fields.ID, SnomedDocument.Fields.RELEASED)
				.filterByModules(moduleIds)
				.streamAsync(context, req -> req.build(codeSystem))
				.forEach( concepts -> {
					processComponentBatch(conceptCount, concepts, releasedIds, unreleasedIds);
				});
		subMonitor.worked(1);
		
		// DESCRIPTIONS
		LOG.info("Processing description ids..");
		AtomicInteger descriptionCount = new AtomicInteger(0);
		SnomedRequests.prepareSearchDescription()
			.setLimit(IndexClientFactory.MAX_PAGE_SIZE)
			.setFields(SnomedDocument.Fields.ID, SnomedDocument.Fields.RELEASED)
			.filterByModules(moduleIds)
			.streamAsync(context, req -> req.build(codeSystem))
			.forEach( descriptions -> {
				processComponentBatch(descriptionCount, descriptions, releasedIds, unreleasedIds);
			});
		subMonitor.worked(1);
		
		// RELATIONSHIPS
		LOG.info("Processing relationship ids..");
		AtomicInteger relationshipCount = new AtomicInteger(0);
		SnomedRequests.prepareSearchRelationship()
			.setLimit(IndexClientFactory.MAX_PAGE_SIZE)
			.setFields(SnomedDocument.Fields.ID, SnomedDocument.Fields.RELEASED)
			.filterByModules(moduleIds)
			.streamAsync(context, req -> req.build(codeSystem))
			.forEach( relationships -> {
				processComponentBatch(relationshipCount, relationships, releasedIds, unreleasedIds);
			});
		subMonitor.worked(1);
	}
	
	private void processComponentBatch(AtomicInteger batchCount, Iterable<? extends BaseComponent> components, 
			Set<String> releasedIds, Set<String> unreleasedIds) {
		LOG.info("Processing batch {}...", batchCount.incrementAndGet());
		for (BaseComponent c : components) {
			if (c.isReleased()) {
				releasedIds.add(c.getId());
			} else {
				unreleasedIds.add(c.getId());
			}
		}
	}
	
	private List<String> getSnomedCodeSystems(ServiceProvider context) {
		return CodeSystemRequests.prepareSearchCodeSystem()
				.setLimit(10_000)
				.filterByToolingId(SnomedTerminologyComponentConstants.TOOLING_ID)
				.streamAsync(context, b -> b.buildAsync())
				.flatMap(CodeSystems::stream)
				.map( cs ->  cs.getId())
				.toList();
	}
	
	@Override
	public List<Permission> getPermissions(ServiceProvider context, Request<ServiceProvider, ?> req) {
		return List.of(Permission.ADMIN);
	}
	
	@Override
	public String getOperation() {
		return Permission.ALL;
	}

}
