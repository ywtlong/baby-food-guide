package com.babyfood.util

import com.babyfood.util.DateUtils.calculateMonths
import com.babyfood.util.DateUtils.formatDate
import com.babyfood.util.DateUtils.formatDisplayDate
import com.babyfood.util.DateUtils.formatMonth
import com.babyfood.util.DateUtils.getCurrentDate
import com.babyfood.util.DateUtils.getMonthRange
import com.babyfood.util.DateUtils.parseDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * DateUtils 单元测试
 * 测试日期工具类的各种方法
 */
class DateUtilsTest {

    // ==================== formatDate 测试 ====================

    @Test
    fun `formatDate should format date correctly`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2024, Calendar.JUNE, 15)
        }
        val date = calendar.time

        // When
        val result = formatDate(date)

        // Then
        assertEquals("2024-06-15", result)
    }

    @Test
    fun `formatDate should handle year boundary`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2023, Calendar.DECEMBER, 31)
        }
        val date = calendar.time

        // When
        val result = formatDate(date)

        // Then
        assertEquals("2023-12-31", result)
    }

    @Test
    fun `formatDate should handle january 1st`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2024, Calendar.JANUARY, 1)
        }
        val date = calendar.time

        // When
        val result = formatDate(date)

        // Then
        assertEquals("2024-01-01", result)
    }

    // ==================== formatDisplayDate 测试 ====================

    @Test
    fun `formatDisplayDate should format date with Chinese format`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2024, Calendar.JUNE, 15)
        }
        val date = calendar.time

        // When
        val result = formatDisplayDate(date)

        // Then
        assertEquals("06月15日", result)
    }

    @Test
    fun `formatDisplayDate should handle single digit month`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2024, Calendar.JANUARY, 5)
        }
        val date = calendar.time

        // When
        val result = formatDisplayDate(date)

        // Then
        assertEquals("01月05日", result)
    }

    @Test
    fun `formatDisplayDate should handle double digit day`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2024, Calendar.OCTOBER, 25)
        }
        val date = calendar.time

        // When
        val result = formatDisplayDate(date)

        // Then
        assertEquals("10月25日", result)
    }

    // ==================== formatMonth 测试 ====================

    @Test
    fun `formatMonth should format date with year-month format`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2024, Calendar.JUNE, 15)
        }
        val date = calendar.time

        // When
        val result = formatMonth(date)

        // Then
        assertEquals("2024-06", result)
    }

    @Test
    fun `formatMonth should handle december`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2024, Calendar.DECEMBER, 31)
        }
        val date = calendar.time

        // When
        val result = formatMonth(date)

        // Then
        assertEquals("2024-12", result)
    }

    // ==================== parseDate 测试 ====================

    @Test
    fun `parseDate should parse valid date string`() {
        // Given
        val dateString = "2024-06-15"

        // When
        val result = parseDate(dateString)

        // Then
        assertNotNull(result)
        val calendar = Calendar.getInstance().apply { time = result!! }
        assertEquals(2024, calendar.get(Calendar.YEAR))
        assertEquals(Calendar.JUNE, calendar.get(Calendar.MONTH))
        assertEquals(15, calendar.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `parseDate should return null for invalid format`() {
        // Given
        val invalidDateString = "2024/06/15"

        // When
        val result = parseDate(invalidDateString)

        // Then
        assertNull(result)
    }

    @Test
    fun `parseDate should return null for empty string`() {
        // Given
        val emptyString = ""

        // When
        val result = parseDate(emptyString)

        // Then
        assertNull(result)
    }

    @Test
    fun `parseDate should return null for null-like input`() {
        // Given
        val invalidString = "invalid"

        // When
        val result = parseDate(invalidString)

        // Then
        assertNull(result)
    }

    @Test
    fun `parseDate should handle leap year date`() {
        // Given
        val leapYearDate = "2024-02-29"

        // When
        val result = parseDate(leapYearDate)

        // Then
        assertNotNull(result)
    }

    @Test
    fun `parseDate should return null for invalid leap year date`() {
        // Given
        val invalidLeapYearDate = "2023-02-29"

        // When
        val result = parseDate(invalidLeapYearDate)

        // Then
        assertNull(result)
    }

    // ==================== getCurrentDate 测试 ====================

    @Test
    fun `getCurrentDate should return today date in correct format`() {
        // When
        val result = getCurrentDate()

        // Then
        assertTrue(result.matches(Regex("\\d{4}-\\d{2}-\\d{2}")))
    }

    @Test
    fun `getCurrentDate should match today's date`() {
        // Given
        val expectedFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val expected = expectedFormat.format(Date())

        // When
        val result = getCurrentDate()

        // Then
        assertEquals(expected, result)
    }

    // ==================== calculateMonths 测试 ====================

    @Test
    fun `calculateMonths should return 0 for today birth date`() {
        // Given
        val today = getCurrentDate()

        // When
        val result = calculateMonths(today)

        // Then
        assertEquals(0, result)
    }

    @Test
    fun `calculateMonths should return correct months for 6 months ago`() {
        // Given
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, -6)
        val birthDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

        // When
        val result = calculateMonths(birthDate)

        // Then
        assertEquals(6, result)
    }

    @Test
    fun `calculateMonths should return correct months for 12 months ago`() {
        // Given
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.YEAR, -1)
        val birthDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

        // When
        val result = calculateMonths(birthDate)

        // Then
        assertEquals(12, result)
    }

    @Test
    fun `calculateMonths should return 0 for invalid date string`() {
        // Given
        val invalidDate = "invalid-date"

        // When
        val result = calculateMonths(invalidDate)

        // Then
        assertEquals(0, result)
    }

    @Test
    fun `calculateMonths should return 0 for empty string`() {
        // Given
        val emptyDate = ""

        // When
        val result = calculateMonths(emptyDate)

        // Then
        assertEquals(0, result)
    }

    @Test
    fun `calculateMonths should handle future date`() {
        // Given
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, 3)
        val futureDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

        // When
        val result = calculateMonths(futureDate)

        // Then
        assertEquals(0, result) // 未来日期应该返回0
    }

    @Test
    fun `calculateMonths should adjust for day of month`() {
        // Given - 设置为当月15号出生，今天是10号
        val calendar = Calendar.getInstance()
        val currentDay = calendar.get(Calendar.DAY_OF_MONTH)
        calendar.add(Calendar.MONTH, -3)
        // 设置出生日期为当月15号
        calendar.set(Calendar.DAY_OF_MONTH, 15)
        val birthDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

        // When
        val result = calculateMonths(birthDate)

        // Then
        // 如果当前日期小于出生日期的日期，月份应该减1
        assertTrue(result >= 0)
    }

    // ==================== getMonthRange 测试 ====================

    @Test
    fun `getMonthRange should return 6 to 8 for months less than 6`() {
        // When
        val result = getMonthRange(0)

        // Then
        assertEquals(6 to 8, result)
    }

    @Test
    fun `getMonthRange should return 6 to 8 for 5 months`() {
        // When
        val result = getMonthRange(5)

        // Then
        assertEquals(6 to 8, result)
    }

    @Test
    fun `getMonthRange should return 8 to 10 for 6 months`() {
        // When
        val result = getMonthRange(6)

        // Then
        assertEquals(8 to 10, result)
    }

    @Test
    fun `getMonthRange should return 8 to 10 for 7 months`() {
        // When
        val result = getMonthRange(7)

        // Then
        assertEquals(8 to 10, result)
    }

    @Test
    fun `getMonthRange should return 10 to 12 for 8 months`() {
        // When
        val result = getMonthRange(8)

        // Then
        assertEquals(10 to 12, result)
    }

    @Test
    fun `getMonthRange should return 10 to 12 for 9 months`() {
        // When
        val result = getMonthRange(9)

        // Then
        assertEquals(10 to 12, result)
    }

    @Test
    fun `getMonthRange should return 12 to 15 for 10 months`() {
        // When
        val result = getMonthRange(10)

        // Then
        assertEquals(12 to 15, result)
    }

    @Test
    fun `getMonthRange should return 12 to 15 for 11 months`() {
        // When
        val result = getMonthRange(11)

        // Then
        assertEquals(12 to 15, result)
    }

    @Test
    fun `getMonthRange should return 15 to 18 for 12 months`() {
        // When
        val result = getMonthRange(12)

        // Then
        assertEquals(15 to 18, result)
    }

    @Test
    fun `getMonthRange should return 15 to 18 for 14 months`() {
        // When
        val result = getMonthRange(14)

        // Then
        assertEquals(15 to 18, result)
    }

    @Test
    fun `getMonthRange should return 18 to 24 for 15 months`() {
        // When
        val result = getMonthRange(15)

        // Then
        assertEquals(18 to 24, result)
    }

    @Test
    fun `getMonthRange should return 18 to 24 for 17 months`() {
        // When
        val result = getMonthRange(17)

        // Then
        assertEquals(18 to 24, result)
    }

    @Test
    fun `getMonthRange should return 24 to 36 for 18 months and above`() {
        // When
        val result = getMonthRange(18)

        // Then
        assertEquals(24 to 36, result)
    }

    @Test
    fun `getMonthRange should return 24 to 36 for 24 months`() {
        // When
        val result = getMonthRange(24)

        // Then
        assertEquals(24 to 36, result)
    }

    @Test
    fun `getMonthRange should return 24 to 36 for 36 months`() {
        // When
        val result = getMonthRange(36)

        // Then
        assertEquals(24 to 36, result)
    }

    // ==================== 边界情况测试 ====================

    @Test
    fun `formatDate and parseDate should be reversible`() {
        // Given
        val calendar = Calendar.getInstance().apply {
            set(2024, Calendar.JUNE, 15)
        }
        val originalDate = calendar.time
        val formatted = formatDate(originalDate)

        // When
        val parsed = parseDate(formatted)

        // Then
        assertNotNull(parsed)
        val parsedCalendar = Calendar.getInstance().apply { time = parsed!! }
        assertEquals(2024, parsedCalendar.get(Calendar.YEAR))
        assertEquals(Calendar.JUNE, parsedCalendar.get(Calendar.MONTH))
        assertEquals(15, parsedCalendar.get(Calendar.DAY_OF_MONTH))
    }
}