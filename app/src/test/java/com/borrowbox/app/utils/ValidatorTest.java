package com.borrowbox.app.utils;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

import java.time.LocalDate;

@RunWith(RobolectricTestRunner.class)
public class ValidatorTest {

    @Test
    public void acceptsGoodInput() {
        assertEquals(Validator.OK, Validator.fullName("Li"));
        assertEquals(Validator.OK, Validator.email("a.b+c@example.co"));
        assertEquals(Validator.OK, Validator.phone("+1 (555) 010-0101"));
        assertEquals(Validator.OK, Validator.newPassword("12345678"));
        assertEquals(Validator.OK, Validator.confirmPassword("a", "a"));
    }

    @Test
    public void rejectsBadInput() {
        assertNotEquals(Validator.OK, Validator.required(""));
        assertNotEquals(Validator.OK, Validator.fullName("me@home"));
        assertNotEquals(Validator.OK, Validator.email("a@b"));
        assertNotEquals(Validator.OK, Validator.phone("12345"));
        assertNotEquals(Validator.OK, Validator.phone("call me 5550101"));
        assertNotEquals(Validator.OK, Validator.newPassword("1234567"));
        assertNotEquals(Validator.OK, Validator.confirmPassword("a", "b"));
        assertNotEquals(Validator.OK, Validator.description("short"));
    }

    @Test
    public void pickerDatesSurviveTheRoundTrip() {
        LocalDate date = LocalDate.of(2027, 1, 31);
        assertEquals(date, DateUtils.fromPickerMillis(DateUtils.toPickerMillis(date)));
    }
}
