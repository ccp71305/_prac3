package com.inttra.mercury.booking.inbound.decline.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import com.inttra.mercury.booking.validation.ValidationHelper;
import org.junit.jupiter.api.Assertions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class CommentValidationsTest {

    private ValidationContext context;
    private DeclineReplaceMessage declineReplaceMessage;
    private CommentValidations commentValidations;
    private HeaderValidations headerValidations;
    private ValidationHelper validationHelper;

    @BeforeMethod
    public void setUp() {
        context = new ValidationContext();
        declineReplaceMessage = new DeclineReplaceMessage();
        commentValidations = new CommentValidations();
        headerValidations = new HeaderValidations(validationHelper);
    }

    @Test
    public void testCarrierCommentsExists() {
        declineReplaceMessage.setGeneralComments(Arrays.asList(TestSupport.genRandomString("COMMENT1_"),
            TestSupport.genRandomString("COMMENT2_")));
        List<ValidationError> errorList = commentValidations.carrierCommentsMustExist(declineReplaceMessage, context);
        Assertions.assertNotNull(errorList);
        Assertions.assertTrue(errorList.isEmpty());
    }

    @Test
    public void testCarrierCommentsDoesNotExists() {
        List<ValidationError> errorList = commentValidations.carrierCommentsMustExist(declineReplaceMessage, context);
        Assertions.assertNotNull(errorList);
        Assertions.assertEquals(1, errorList.size());
        Assertions.assertEquals(CommentValidations.ERROR_206800,errorList.get(0).getKey());
    }

    @Test
    public void testCheckCreationDateNotNull() {
        declineReplaceMessage.setCreationDate(null);
        List<ValidationError> errors =
                headerValidations.mustExistCreationDate(declineReplaceMessage, null);
        Assertions.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderValidations.ERROR_206009)).collect(Collectors.toList());
        Assertions.assertEquals(errors.size(), 1);
    }

    @Test
    public void testCheckCreationDateNotProvided() {
        List<ValidationError> errors =
                headerValidations.mustExistCreationDate(declineReplaceMessage, null);
        Assertions.assertNotNull(errors);
        errors = errors.stream().filter(p -> p.getCode().equals(HeaderValidations.ERROR_206009)).collect(Collectors.toList());
        Assertions.assertEquals(errors.size(), 1);
    }
}
