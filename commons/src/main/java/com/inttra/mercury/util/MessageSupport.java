package com.inttra.mercury.util;

import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class MessageSupport {
	
	private String bundleName;
	
	private ConcurrentMap<Locale, ResourceBundle> messages = new ConcurrentHashMap<Locale, ResourceBundle>();

	public MessageSupport(String bundleName) {
		this.bundleName = String.format("i18n/%s", bundleName);
	}
	
	public Optional<String> getString(String key) {
		return getString(key, Locale.getDefault());
	}
	
	public Optional<String> getString(String key, Locale locale) {
		Optional<ResourceBundle> orb = Optional.ofNullable(messages.computeIfAbsent(locale, x -> ResourceBundle.getBundle(bundleName, x)));
		if (orb.isPresent()) {
			try {
				return orb.map(x -> x.getString(key));
			}
			catch (MissingResourceException e) {
				return Optional.empty();
			}
		}
		else {
			return Optional.empty();
		}
	}
	
	public String getString(String key, String keyIfMissing) {
		return getString(key, keyIfMissing, Locale.getDefault());
	}
	
	public String getString(String key, String keyIfMissing, Locale locale) {
		Optional<String> s = getString(key, locale);
		if (s.isPresent()) {
			return s.get();
		}
		else {
			return getString(keyIfMissing).orElseThrow(() -> new IllegalArgumentException(String.format("No such key %s in bundle %s", keyIfMissing, bundleName)));
		}
	}
	
}
