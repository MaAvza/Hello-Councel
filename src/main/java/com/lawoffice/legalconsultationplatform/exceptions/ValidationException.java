package com.lawoffice.legalconsultationplatform.exceptions;

public class ValidationException extends RuntimeException
{
  public ValidationException(String message)
  {
    super(message);
  }
}