package ez.provenledger.domain;

import static org.junit.jupiter.api.Assertions.*;

import ez.provenledger.domain.exception.*;
import java.math.*;
import java.util.*;
import org.junit.jupiter.api.*;

class MoneyTest {

  @Test
  void test_creation_with_valid_amount_and_currency_succeeds() {
    Money money = Money.of(new BigDecimal("10.00"), Currency.getInstance("USD"));
    assertEquals(BigDecimal.valueOf(10.00).setScale(2, RoundingMode.CEILING), money.amount());
    assertEquals(Currency.getInstance("USD"), money.currency());
  }

  @Test
  void test_creation_pads_scale_when_input_has_less_precision_than_currency() {
    Money money = Money.of("10", Currency.getInstance("USD"));
    assertEquals(2, money.amount().scale());
    assertEquals("10.00", money.amount().toString());
    assertEquals(Money.of("10.00", "USD"), money);
  }

  @Test
  void test_creation_rejects_amount_with_more_precision_than_currency_allows() {
    Assertions.assertThrows(
        InvalidMoneyScaleException.class,
        () -> {
          Money.of("10.001", "USD");
        },
        "Expected InvalidMoneyScaleException to be thrown for amount with too much precision");
  }

  @Test
  void test_creation_with_jpy_zero_decimal_currency_works() {
    Money money = Money.of("100", "JPY");
    assertEquals(0, money.amount().scale());
  }

  @Test
  void test_creation_rejects_jpy_with_decimals() {
    Assertions.assertThrows(
        InvalidMoneyScaleException.class,
        () -> {
          Money.of("100.5", "JPY");
        },
        "Expected InvalidMoneyScaleException to be thrown for JPY amount with decimals");
  }

  @Test
  void test_creation_rejects_null_amount() {
    Assertions.assertThrows(
        NullPointerException.class,
        () -> {
          Money.of((String) null, "USD");
        },
        "Expected NullPointerException to be thrown for null amount");
  }

  @Test
  void test_creation_rejects_null_currency() {
    Assertions.assertThrows(
        NullPointerException.class,
        () -> {
          Money.of(BigDecimal.ONE, (Currency) null);
        },
        "Expected NullPointerException to be thrown for null currency");
  }

  @Test
  void test_add_same_currency_returns_sum() {
    Money first = Money.of("10.00", "USD");
    Money second = Money.of("5.50", "USD");

    Money result = first.add(second);

    assertEquals(Money.of("15.50", "USD"), result);
  }

  @Test
  void test_add_different_currency_throws() {
    Money first = Money.of("10.00", "USD");
    Money second = Money.of("10.00", "EUR");

    Assertions.assertThrows(
        CurrencyMismatchException.class,
        () -> {
          first.add(second);
        },
        "Expected CurrencyMismatchException to be thrown when adding different currencies");
  }

  @Test
  void test_subtract_same_currency_returns_difference() {
    Money first = Money.of("10.00", "USD");
    Money second = Money.of("3.00", "USD");

    Money result = first.subtract(second);

    assertEquals(Money.of("7.00", "USD"), result);
  }

  @Test
  void test_subtract_can_produce_negative_result() {
    Money first = Money.of("3.00", "USD");
    Money second = Money.of("10.00", "USD");

    Money result = first.subtract(second);

    assertEquals(Money.of("-7.00", "USD"), result);
    assertEquals(-1, result.amount().signum());
  }

  @Test
  void test_subtract_different_currency_throws() {
    Money first = Money.of("10.00", "USD");
    Money second = Money.of("10.00", "EUR");

    Assertions.assertThrows(
        CurrencyMismatchException.class,
        () -> {
          first.subtract(second);
        },
        "Expected CurrencyMismatchException to be thrown when subtracting different currencies");
  }

  @Test
  void test_negate_flips_sign() {
    Money money = Money.of("10.00", "USD");

    Money result = money.negate();

    assertEquals(Money.of("-10.00", "USD"), result);
  }

  @Test
  void test_negate_of_zero_is_zero() {
    Money money = Money.of("0.00", "USD");

    Money result = money.negate();

    assertEquals(0, result.amount().signum());
  }

  @Test
  void test_negate_returns_new_instance_not_mutated_original() {
    Money original = Money.of("10.00", "USD");

    Money negated = original.negate();

    assertNotSame(original, negated);
    assertEquals(Money.of("10.00", "USD"), original);
    assertTrue(negated.amount().signum() < 0);
  }

  @Test
  void test_isZero_returns_true_for_zero_amount() {
    Money money = Money.of("0.00", "USD");
    assertTrue(money.isZero());
  }

  @Test
  void test_isZero_returns_true_regardless_of_scale() {
    Money money = Money.of("0", "JPY");
    assertTrue(money.isZero());
  }

  @Test
  void test_isZero_returns_false_for_negative() {
    Money money = Money.of("-0.01", "USD");

    assertFalse(money.isZero());
  }

  @Test
  void test_isPositive_strict_excludes_zero() {
    Money money = Money.of("0.00", "USD");
    assertFalse(money.isPositive());
  }

  @Test
  void test_isNegative_strict_excludes_zero() {
    Money money = Money.of("0.00", "USD");
    assertFalse(money.isNegative());
  }

  @Test
  void test_equality_normalized_scale_makes_logically_equal_amounts_equal() {
    Currency usd = Currency.getInstance("USD");
    Money first = new Money(new BigDecimal("10.0"), usd);
    Money second = new Money(new BigDecimal("10.00"), usd);

    assertEquals(first, second);
    assertEquals(first.hashCode(), second.hashCode());
  }

  @Test
  void test_equality_different_amounts_not_equal() {
    Money first = Money.of("10.00", "USD");
    Money second = Money.of("10.01", "USD");

    assertNotEquals(first, second);
  }

  @Test
  void test_equality_different_currencies_not_equal() {
    Money first = Money.of("10.00", "USD");
    Money second = Money.of("10.00", "EUR");

    assertNotEquals(first, second);
  }

  @Test
  void test_immutability_add_does_not_mutate_either_operand() {
    Money first = Money.of("10.00", "USD");
    Money second = Money.of("5.00", "USD");

    Money result = first.add(second);

    assertEquals(Money.of("15.00", "USD"), result);
    assertEquals(Money.of("10.00", "USD"), first);
    assertEquals(Money.of("5.00", "USD"), second);
  }
}
