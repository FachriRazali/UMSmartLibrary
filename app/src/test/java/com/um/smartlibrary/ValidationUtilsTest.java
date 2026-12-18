package com.um.smartlibrary;

import com.um.smartlibrary.utils.ValidationUtils;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ValidationUtilsTest {

    @Test
    public void validUmStudentEmails_returnTrue() {
        assertTrue(ValidationUtils.isValidUmStudentEmail("ahmad.ali@siswa.um.edu.my"));
        assertTrue(ValidationUtils.isValidUmStudentEmail("U2100456@SISWA.UM.EDU.MY"));
        assertTrue(ValidationUtils.isValidUmStudentEmail("  nurul_huda@siswa.um.edu.my  "));
    }

    @Test
    public void nonUmEmails_returnFalse() {
        assertFalse(ValidationUtils.isValidUmStudentEmail("student@gmail.com"));
        assertFalse(ValidationUtils.isValidUmStudentEmail("lecturer@um.edu.my"));
        assertFalse(ValidationUtils.isValidUmStudentEmail("invalid-email"));
        assertFalse(ValidationUtils.isValidUmStudentEmail(""));
        assertFalse(ValidationUtils.isValidUmStudentEmail(null));
    }

    @Test
    public void passwordValidation_enforcesMinLengthSix() {
        assertTrue(ValidationUtils.isValidPassword("123456"));
        assertTrue(ValidationUtils.isValidPassword("umLibrary2025"));
        assertFalse(ValidationUtils.isValidPassword("12345"));
        assertFalse(ValidationUtils.isValidPassword(null));
    }
}
