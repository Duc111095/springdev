package com.ducnh.springdev.utils.reflection;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aot.hint.MemberCategory;
import org.springframework.aot.hint.RuntimeHints;
import org.springframework.util.ClassUtils;

public final class RuntimeHintsHelper {

	/**
	 * The logger
	 */
	
	private static final Logger LOG = LoggerFactory.getLogger(RuntimeHintsHelper.class);
	
	private RuntimeHintsHelper() {
		
	}
	
	public static void registerClassHierarchy(RuntimeHints hints, ClassLoader classLoader, String className,
		MemberCategory... memberCategories) {
		try {
			registerClassHierarchy(hints, ClassUtils.forName(className, classLoader), memberCategories);
		} catch (ClassNotFoundException | NoClassDefFoundError e) {
			LOG.debug("The class {} cannot be found", className);
		}
	}
	
	public static void registerClassHierarchy(RuntimeHints hints, Class<?> clazz, MemberCategory...memberCategories) {
		if (clazz.isInterface() || clazz.isArray()) {
			return;
		}
		while (clazz != Object.class) {
			hints.reflection().registerType(clazz, memberCategories);
			clazz = clazz.getSuperclass();
		}
	}
}
