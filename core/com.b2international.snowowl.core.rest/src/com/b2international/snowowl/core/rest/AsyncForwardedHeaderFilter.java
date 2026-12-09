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
package com.b2international.snowowl.core.rest;

import java.io.IOException;

import org.springframework.web.filter.ForwardedHeaderFilter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Customized Spring {@link ForwardedHeaderFilter} that properly strips off the context path for async executions and supplies it to the underlying
 * dispatcher at all times to avoid it calculating an incorrect request path.
 * 
 * @since 10.5.0
 */
public class AsyncForwardedHeaderFilter extends ForwardedHeaderFilter {

	public AsyncForwardedHeaderFilter() {
		super();
		setUseForwardedPrefix(true); // just to make sure if the default changes we still enable the use of X-Forwarded-Prefix
	}
	
	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		// additional safe-guard as other Forwarded headers might be present, but not the Prefix, so skip execution for such requests
		if (request.getHeader("X-Forwarded-Prefix") == null) {
			super.doFilterInternal(request, response, filterChain);
			return;
		}
		
		// XXX locally everything runs on the /snowowl context at all times, but when there is a prefix supplied we need to strip down the context and supply the path manually so the async execution properly finds its way to the right handler
		// requestURI is always the full local contextified URI, so we only need to strip that down and we are good
		final String pathInContext = request.getRequestURI().substring(request.getContextPath().length());
		super.doFilterInternal(request, response, (req, res) -> {
			filterChain.doFilter(new AsyncDispatchPathRequest((HttpServletRequest) req, pathInContext), res);
		});
	}
	
	private static class AsyncDispatchPathRequest extends HttpServletRequestWrapper {
		
		private final String pathInContext;

		public AsyncDispatchPathRequest(HttpServletRequest request, String pathInContext) {
			super(request);
			this.pathInContext = pathInContext;
		}
		
		@Override
		public AsyncContext startAsync(ServletRequest servletRequest, ServletResponse servletResponse) throws IllegalStateException {
			return new DispatchPathAsyncContext(super.startAsync(servletRequest, servletResponse), pathInContext);
		}
		
	}
	
	private record DispatchPathAsyncContext(AsyncContext delegate, String pathInContext) implements AsyncContext {

		@Override
		public ServletRequest getRequest() {
			return delegate.getRequest();
		}

		@Override
		public ServletResponse getResponse() {
			return delegate.getResponse();
		}

		@Override
		public boolean hasOriginalRequestAndResponse() {
			return delegate.hasOriginalRequestAndResponse();
		}

		@Override
		public void dispatch() {
			// XXX ensure we delegate the request execution with the captured path at all times, otherwise ServetChannel does it magic in Jetty and removes the first part of the path unnecessarily
			dispatch(pathInContext);
		}
		
		@Override
		public void dispatch(String path) {
			delegate.dispatch(path);
		}

		@Override
		public void dispatch(ServletContext context, String path) {
			delegate.dispatch(context, path);
		}

		@Override
		public void complete() {
			delegate.complete();
		}

		@Override
		public void start(Runnable run) {
			delegate.start(run);
		}

		@Override
		public void addListener(AsyncListener listener) {
			delegate.addListener(listener);
		}

		@Override
		public void addListener(AsyncListener listener, ServletRequest servletRequest, ServletResponse servletResponse) {
			delegate.addListener(listener, servletRequest, servletResponse);
		}

		@Override
		public <T extends AsyncListener> T createListener(Class<T> clazz) throws ServletException {
			return delegate.createListener(clazz);
		}

		@Override
		public void setTimeout(long timeout) {
			delegate.setTimeout(timeout);
		}

		@Override
		public long getTimeout() {
			return delegate.getTimeout();
		}
		
	}
	
}
