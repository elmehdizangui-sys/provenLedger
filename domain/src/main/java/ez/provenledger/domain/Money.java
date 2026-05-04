package ez.provenledger.domain;

import ez.provenledger.domain.exception.*;
import java.math.*;
import java.util.*;

public record Money(BigDecimal amount, Currency currency) {

  public Money {
    Objects.requireNonNull(amount, "Amount cannot be null");
    Objects.requireNonNull(currency, "Currency should not be null");

    if (amount.scale() > currency.getDefaultFractionDigits()) {
      throw new InvalidMoneyScaleException(
          "Amount scale cannot be greater than currency default fraction digits");
    }
  }

  public Money add(Money other) {
    if (!this.currency.equals(other.currency)) {
      throw new CurrencyMismatchException("Cannot add Money with different currencies");
    }
    return new Money(this.amount.add(other.amount), this.currency);
  }

  public Money subtract(Money other) {
    if (!this.currency.equals(other.currency)) {
      throw new CurrencyMismatchException("Cannot subtract Money with different currencies");
    }
    return new Money(this.amount.subtract(other.amount), this.currency);
  }

  public Money negate() {
    return new Money(this.amount.negate(), this.currency);
  }

  public boolean isZero() {
    return this.amount.compareTo(BigDecimal.ZERO) == 0;
  }

  public boolean isPositive() {
    return this.amount.compareTo(BigDecimal.ZERO) > 0;
  }

  public boolean isNegative() {
    return this.amount.compareTo(BigDecimal.ZERO) < 0;
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj) return true;
    if (obj == null || getClass() != obj.getClass()) return false;
    Money money = (Money) obj;
    return amount
            .setScale(currency.getDefaultFractionDigits(), RoundingMode.CEILING)
            .equals(
                money.amount.setScale(
                    money.currency.getDefaultFractionDigits(), RoundingMode.CEILING))
        && currency.equals(money.currency);
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        amount.setScale(currency.getDefaultFractionDigits(), RoundingMode.CEILING), currency);
  }

  public static Money of(BigDecimal amount, Currency currency) {
    validateInputs(amount, currency);

    return new Money(amount, currency);
  }

  public static Money of(String amount, Currency currency) {
    validateInputs(amount, currency);

    return new Money(
        new BigDecimal(amount).setScale(currency.getDefaultFractionDigits(), RoundingMode.CEILING),
        currency);
  }

  public static Money of(String amount, String currency) {
    validateInputs(amount, currency);
    Currency c = Currency.getInstance(currency);
    return new Money(new BigDecimal(amount), c);
  }

  private static <A, S> void validateInputs(A amount, S currency) {
    if (amount == null) {
      throw new NullPointerException("Amount cannot be null");
    }
    if (currency == null) {
      throw new NullPointerException("Currency cannot be null");
    }
  }
}
