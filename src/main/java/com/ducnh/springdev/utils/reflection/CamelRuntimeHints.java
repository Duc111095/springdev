package com.ducnh.springdev.utils.reflection;

import static com.ducnh.springdev.utils.reflection.RuntimeHintsHelper.registerClassHierarchy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.aot.hint.RuntimeHintsRegistrar;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;

public class CamelRuntimeHints implements RuntimeHintsRegistrar{

	private static final Logger LOG = LoggerFactory.getLogger(CamelRuntimeHints.class);
	
	@Override
	public void registerHints(RuntimeHints hints, ClassLoader classLoader) {
		// Give access to the catalog
		hints.resources().registerPattern("com/ducnh/springdev/main/*.properties");
		registerCamelService(hints, classLoader);
		hints.reflection().registerType(java.util.List.class, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS,
				MemberCategory.INVOKE_PUBLIC_METHODS);
		hints.reflection().registerType(java.util.Collection.class, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS,
				MemberCategory.INVOKE_PUBLIC_METHODS);
	}

	private static void registerCamelService(RuntimeHints hints, ClassLoader classLoader) {
		hints.resources().registerPattern("META-INF/services/org/apache/camel/*");
		PathMatchingResourcePatternResolver resolver = new PathMatchingResourcePatternResolver(classLoader);
		try {
			for (Resource resource : resolver.getResources("classpath*:META-INF/services/org/apache/camel/**")) {
				String filename = resource.getFilename();
				if (filename == null || filename.isBlank() || filename.endsWith(".properties")) {
					continue;
				}
				try (BufferedReader reader = new BufferedReader(
						new StringReader(resource.getContentAsString(StandardCharsets.UTF_8)))) {
					String line = reader.readLine();
					String prefixClass = "class=";
					while (line != null) {
						if (line.startsWith("#") || line.isBlank()) {
							line = reader.readLine();
							continue;
						}
						String className = line.trim();
						if (line.startsWith(prefixClass)) {
							className = line.substring(prefixClass.length());
						}
						LOG.debug("Found the class {} to register", className);
						registerClassHierarchy(hints, classLoader, className, MemberCategory.INVOKE_PUBLIC_CONSTRUCTORS, 
								MemberCategory.INVOKE_DECLARED_METHODS, MemberCategory.INVOKE_PUBLIC_METHODS,
								MemberCategory.INTROSPECT_DECLARED_METHODS, MemberCategory.INTROSPECT_PUBLIC_METHODS);
						line = reader.readLine();
					}
				}
			}
		} catch (IOException e) {
			LOG.debug("Could not load the Camel services: {}", e.getMessage());
		}
	}
}
