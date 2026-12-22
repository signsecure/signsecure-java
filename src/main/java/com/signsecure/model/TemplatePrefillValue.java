package com.signsecure.model;

/** A sender-prefill value can be a string, boolean, number, or list of strings. */
public record TemplatePrefillValue(String fieldId, String fieldKey, Object value) {}
