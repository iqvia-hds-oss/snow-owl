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
import java.io.OutputStream;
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
		final Collection<?> items;
		if (response instanceof Collection<?>) {
			items = (Collection<Object>) response;
		} else if (response instanceof CollectionResource<?>) {
			items = ((CollectionResource<?>) response).getItems();
		} else {
			items = null;
		}
		
		if (!items.isEmpty()) {
			output.getHeaders().setContentType(MEDIA_TYPE);
			output.getHeaders().set(CONTENT_DISPOSITION, ATTACHMENT);
			try (OutputStream out = output.getBody()) {
				final CsvMapper mapper = new CsvMapper();
				mapper.readerFor(Collection.class);
				
				// XXX The mapper is auto closing the writer after the first write out for some reason
				mapper.configure(JsonGenerator.Feature.AUTO_CLOSE_TARGET, false);
				// XXX this will enable " around strings however empty values will not be written as ""
				mapper.enable(CsvGenerator.Feature.ALWAYS_QUOTE_STRINGS);
				
				Class<?> clazz = items.iterator().next().getClass();
				ComponentCsvMapping annotation = clazz.getAnnotation(ComponentCsvMapping.class);

				if (annotation != null) {
					final ComponentCsvMapper<?> componentMapper = instantiateMapper(annotation);
					
					// Map each component and collect mentioned headers
					final Set<String> encounteredHeaders = new LinkedHashSet<>();
					final List<? extends Map<String, String>> mappedItems = items.stream()
						.flatMap(item -> mapUsing(componentMapper, item).stream())
						.peek(item -> encounteredHeaders.addAll(item.keySet()))
						.toList();
					
					// Pre-fill headers in preferred order, but only with encountered headers,
					// then add remaining headers as well in encountered order
					final Set<String> headers = new LinkedHashSet<>();
					componentMapper.getPreferredHeaderOrder().stream()	
						.filter(encounteredHeaders::contains)
						.forEach(headers::add);
					headers.addAll(encounteredHeaders);
					
					// Pad rows with empty strings for missing columns,
					// this is not mandatory just a styling decision
					final List<Map<String, String>> paddedItems = mappedItems.stream()
						.map(row -> {
							Map<String, String> map = new LinkedHashMap<>(row);
							headers.forEach(header -> map.computeIfAbsent(header, _ -> ""));
							return map;
						})
						.toList();
					
					final CsvSchema schema = CsvSchema.builder()
						.setUseHeader(true)
						.setColumnSeparator('\t')
						.addColumns(headers, ColumnType.STRING)
						.build();

					mapper.writer(schema)
						.writeValues(out)
						.writeAll(paddedItems);
					
				} else {
					// Best effort conversion without CSV mapper
					final CsvSchema schema = mapper.schemaFor(clazz)
						.withHeader()
						.withColumnSeparator('\t');
					mapper.writer(schema)
						.writeValues(out)
						.writeAll(items);					
				}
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
