package com.inttra.mercury.registration.service;

import com.inttra.mercury.registration.model.AcceptedValues;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.hibernate.validator.constraints.NotEmpty;
import org.junit.Assert;
import org.junit.Test;

import javax.validation.ValidationException;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ValidationSupportTest {

  @Test
  public void validateFields() {

    TestValidationObject validationObject = TestValidationObject.builder()
            .fName("FirstNameFirstNameFirstNameFirstNameFirstNameFirstNameFirstNameFirstName")
            .build();
    Set<ValidationException> validationExceptionSet = ValidationSupport.validateFields(validationObject);

    Assert.assertNotNull(validationExceptionSet);
    Assert.assertEquals(4, validationExceptionSet.size());
    List<String> errorMessageList = validationExceptionSet.stream()
            .map(vExe -> vExe.getMessage())
            .collect(Collectors.toList());
    Assert.assertTrue(errorMessageList.contains("NullExceptionMessage"));
    Assert.assertTrue(errorMessageList.contains("SizeExceptionMessage"));
    Assert.assertTrue(errorMessageList.contains("EmptyExceptionMessage"));
    Assert.assertTrue(errorMessageList.contains("AcceptedValuesException"));
  }

  @Builder
  @Data
  @AllArgsConstructor
  private static class TestValidationObject {

    @NotNull(message = "NullExceptionMessage")
    private Integer id;

    @Size(max = 50, message = "SizeExceptionMessage")
    private String fName;

    @NotEmpty(message = "EmptyExceptionMessage")
    private String lName;

    @AcceptedValues(acceptedValues = {"Bengaluru", "Parsippany"}, message = "AcceptedValuesException")
    private String city;


  }
}
