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
package com.b2international.snowowl.core.domain;

import java.util.List;
import java.util.Map;

/**
 * @since 10.5.0
 */
public interface ComponentCsvMapper<T> {
	
	/**
	 * List of preferred headers which should be always present in the CSV file in this order, even in empty files.
	 * Note that the final CSV might have other "dynamic" headers but those should all appear after these in the generated CSV.
	 * 
	 * @return Preferred headers
	 */
	public default List<String> getPreferredHeaders() {
		return List.of();
	}
	
	/**
	 * Map item as one or more CSV rows.
	 * 
	 * @param component
	 * @return CSV rows
	 */
	public List<? extends Map<String, String>> toRows(T component);
}
