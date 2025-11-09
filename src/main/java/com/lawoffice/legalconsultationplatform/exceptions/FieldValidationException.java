package com.lawoffice.legalconsultationplatform.exceptions;

/**
 * Exception that includes field-specific validation information
 */
public class FieldValidationException extends ValidationException {
  private final String fieldName;
  private final boolean clearField;

  public FieldValidationException(String fieldName, String message, boolean clearField) {
    super(message);
    this.fieldName = fieldName;
    this.clearField = clearField;
  }

  public String getFieldName() {
    return fieldName;
  }

  public boolean shouldClearField() {
    return clearField;
  }
}