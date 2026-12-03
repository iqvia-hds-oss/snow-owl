/*
 * Copyright 2011-2026 B2i Healthcare, https://b2ihealthcare.com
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
package com.b2international.snowowl.core.rest.util;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.nio.charset.StandardCharsets;
import java.util.*;

import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;

import com.b2international.commons.exceptions.NotImplementedException;
import com.b2international.snowowl.core.domain.CollectionResource;
import com.b2international.snowowl.core.domain.ComponentCsvMapper;
import com.b2international.snowowl.core.domain.ComponentCsvMapping;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.dataformat.csv.CsvGenerator;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import com.fasterxml.jackson.dataformat.csv.CsvSchema.ColumnType;

/**
 * @since 6.13
 */
public class CsvMessageConverter extends AbstractHttpMessageConverter<Object> {
	
	private static final String ATTACHMENT = "attachment";
	private static final String CONTENT_DISPOSITION = "Content-Disposition";

	public static final MediaType MEDIA_TYPE = new MediaType("text", "csv", StandardCharsets.UTF_8);

	public CsvMessageConverter() {
		super(MEDIA_TYPE);
	}

	@Override
	protected boolean supports(Class<?> clazz) {
		return Collection.class.isAssignableFrom(clazz) || CollectionResource.class.isAssignableFrom(clazz);
	}
	
	
	@Override
	protected void writeInternal(Object response, HttpOutputMessage output) throws IOException, HttpMessageNotWritableException {
		final ComponentCsvMapping annotation;
		final Collection<?> items;
		
		if (response instanceof Collection<?>) {
			items = (Collection<?>) response;
			annotation = null;
		} else if (response instanceof CollectionResource<?> collectionResource) {
			items = collectionResource.getItems();
			annotation = collectionResource.getClass().getAnnotation(ComponentCsvMapping.class);
		} else {
			throw new IllegalStateException("Should not happen");
		}
		
		final CsvMapper mapper = new CsvMapper();
		// XXX The mapper is auto closing the writer after the first write out for some reason
		mapper.configure(JsonGenerator.Feature.AUTO_CLOSE_TARGET, false);
		// This will always enable " around strings
		mapper.enable(CsvGenerator.Feature.ALWAYS_QUOTE_STRINGS);
		
		if (annotation != null) {
			output.getHeaders().setContentType(MEDIA_TYPE);
			output.getHeaders().set(CONTENT_DISPOSITION, ATTACHMENT);				
			final ComponentCsvMapper<?> componentMapper = instantiateMapper(annotation);
			// Initialize using preferred headers and collect additional dynamic headers during mapping
			final Set<String> headers = new LinkedHashSet<>(componentMapper.getPreferredHeaders());
			
			final List<? extends Map<String, String>> rows = items.stream()
				.flatMap(item -> mapUsing(componentMapper, item).stream())
				.peek(item -> headers.addAll(item.keySet()))
				.map(LinkedHashMap::new)
				.toList();
			
			// Pad rows with empty strings for missing columns,
			// this is not really mandatory just a styling decision
			rows.forEach(row -> headers.forEach(header -> row.putIfAbsent(header, "")));
			
			final CsvSchema schema = CsvSchema.builder()
				.setUseHeader(true)
				.setColumnSeparator('\t')
				.setEscapeChar('\\')
				.addColumns(headers, ColumnType.STRING)
				.build();

			mapper.writer(schema)
				.writeValues(output.getBody())  // Stream is closed by Spring
				.writeAll(rows);
		} else {
			// Best effort conversion using default CSV mapper
			// XXX: if there are no items then we return nothing
			if (!items.isEmpty()) {
				output.getHeaders().setContentType(MEDIA_TYPE);
				output.getHeaders().set(CONTENT_DISPOSITION, ATTACHMENT);
				Class<?> clazz = items.iterator().next().getClass();
				final CsvSchema schema = mapper.schemaFor(clazz)
					.withHeader()
					.withColumnSeparator('\t')
					.withEscapeChar('\\');
				mapper.writer(schema)
					.writeValues(output.getBody())  // Stream is closed by Spring
					.writeAll(items);
			}
		}
	}

	@Override
	protected Collection<Object> readInternal(Class<? extends Object> clazz, HttpInputMessage inputMessage)
			throws IOException, HttpMessageNotReadableException {
		throw new NotImplementedException();
	}
	
	private static ComponentCsvMapper<?> instantiateMapper(ComponentCsvMapping annotation) {
		try {
		    return annotation.using().getDeclaredConstructor().newInstance();
		} catch (InstantiationException
		        | IllegalAccessException
		        | InvocationTargetException
		        | NoSuchMethodException e) {
		    throw new RuntimeException("Failed to instantiate csv mapper", e);
		}
	}
	
	@SuppressWarnings("unchecked")
	private static <T> List<? extends Map<String, String>> mapUsing(final ComponentCsvMapper<?> mapper, final Object item) {
	    return ((ComponentCsvMapper<T>) mapper).toRows((T) item);
	}
	
}
