package org.example.dataproviders;

import org.example.utils.TestDataUtils;
import org.testng.annotations.DataProvider;

/**
 * Test data for data-driven tests (TestNG @DataProvider).
 *
 * Each method returns a table: one Object[] per row, and TestNG runs the test
 * method once for every row, passing the row's values as method arguments.
 * The first value of every row is the test case ID, so the report shows which
 * case each run belongs to.
 *
 * Test classes use it with:
 *   @Test(dataProvider = "categories", dataProviderClass = TestDataProvider.class)
 */
public final class TestDataProvider {

    private TestDataProvider() {
        // only static data methods
    }

    /** Equivalence partitions of the category menu: { id, category, product that must be shown, product that must not }. */
    @DataProvider(name = "categories")
    public static Object[][] categories() {
        return new Object[][]{
                {"HP-03a", "Phones", "Samsung galaxy s6", "MacBook Pro"},
                {"HP-03b", "Laptops", "MacBook Pro", "Samsung galaxy s6"},
                {"HP-03c", "Monitors", "Apple monitor 24", "Samsung galaxy s6"},
        };
    }

    /** Empty-field partitions for the Sign up form: { id, username, password }. */
    @DataProvider(name = "signUpEmptyFields")
    public static Object[][] signUpEmptyFields() {
        return new Object[][]{
                {"REG-03", "", TestDataUtils.DEFAULT_PASSWORD},
                {"REG-04", TestDataUtils.uniqueUsername(), ""},
                {"REG-05", "", ""},
        };
    }

    /** Empty-field partitions for the Log in form: { id, username, password }. */
    @DataProvider(name = "loginEmptyFields")
    public static Object[][] loginEmptyFields() {
        return new Object[][]{
                {"LOG-04a", "", TestDataUtils.DEFAULT_PASSWORD},
                {"LOG-04b", "qa_any_user", ""},
                {"LOG-04c", "", ""},
        };
    }

    /** Missing required order fields: { id, name, credit card }. Country, city, month and year are always filled. */
    @DataProvider(name = "missingOrderFields")
    public static Object[][] missingOrderFields() {
        return new Object[][]{
                {"ORD-04", "", "4111111111111111"},
                {"ORD-05", "Test User", ""},
                {"ORD-06", "", ""},
        };
    }
}
