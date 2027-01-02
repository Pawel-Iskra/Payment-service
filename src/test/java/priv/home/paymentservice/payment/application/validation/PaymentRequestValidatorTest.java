package priv.home.paymentservice.payment.application.validation;

import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import priv.home.paymentservice.payment.api.dto.CreatePaymentRequest;
import priv.home.paymentservice.payment.api.dto.CreditorRequest;
import priv.home.paymentservice.payment.api.dto.DebtorRequest;
import priv.home.paymentservice.payment.exception.PaymentRequestValidatorException;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;

@ExtendWith(MockitoExtension.class)
class PaymentRequestValidatorTest {

    private static final BigDecimal VALID_AMOUNT = new BigDecimal("1234.56");
    private static final String CURRENCY_PLN = "PLN";
    private static final String END_TO_END_ID = "E2E-20261108-001";
    private static final String DEBTOR_IBAN = "PL93109024023152899461927776";
    private static final String CREDITOR_IBAN = "PL82109024029148361863856384";
    private static final String DEBTOR_NAME = "Debtor Name";
    private static final String CREDITOR_NAME = "Creditor Name";
    private static final DebtorRequest DEBTOR_REQUEST = new DebtorRequest(DEBTOR_NAME, DEBTOR_IBAN);
    private static final CreditorRequest CREDITOR_REQUEST = new CreditorRequest(CREDITOR_NAME, CREDITOR_IBAN);


    @Mock
    private CurrencyValidator currencyValidator;
    @InjectMocks
    private PaymentRequestValidator paymentRequestValidator;


    @ParameterizedTest
    @MethodSource("validateIbanTestSource")
    public void shouldTestDebtorIbanNumbers(String debtorIban, boolean expectedValid) {
        // given
        CreatePaymentRequest paymentRequest = getPaymentRequestProvideDebtorIban(debtorIban);
        Mockito.when(currencyValidator.isCurrencyValid(any())).thenReturn(true);

        // when + then
        if (expectedValid) {
            assertDoesNotThrow(
                    () -> paymentRequestValidator.validateCurrencyAndIban(paymentRequest));
        } else {
            PaymentRequestValidatorException thrown = assertThrows(
                    PaymentRequestValidatorException.class,
                    () -> paymentRequestValidator.validateCurrencyAndIban(paymentRequest)
            );
            assertThat(thrown.getErrors())
                    .singleElement()
                    .satisfies(error ->
                            assertThat(error).isEqualTo(PaymentValidationError.INVALID_DEBTOR_IBAN)
                    );
        }
    }

    @ParameterizedTest
    @MethodSource("validateIbanTestSource")
    public void shouldTestCreditorIbanNumbers(String creditorIban, boolean expectedValid) {
        // given
        CreatePaymentRequest paymentRequest = getPaymentRequestProvideCreditorIban(creditorIban);
        Mockito.when(currencyValidator.isCurrencyValid(any())).thenReturn(true);

        // when + then
        if (expectedValid) {
            assertDoesNotThrow(
                    () -> paymentRequestValidator.validateCurrencyAndIban(paymentRequest));
        } else {
            PaymentRequestValidatorException thrown = assertThrows(
                    PaymentRequestValidatorException.class,
                    () -> paymentRequestValidator.validateCurrencyAndIban(paymentRequest)
            );
            assertThat(thrown.getErrors())
                    .singleElement()
                    .satisfies(error ->
                            assertThat(error).isEqualTo(PaymentValidationError.INVALID_CREDITOR_IBAN)
                    );
        }
    }

    @ParameterizedTest
    @MethodSource("validateCurrencySource")
    public void shouldTestCurrency(String currency, boolean expectedValid) {
        // given
        CreatePaymentRequest paymentRequest = getPaymentRequestProvideCurrency(currency);
        Mockito.when(currencyValidator.isCurrencyValid(currency)).thenReturn(expectedValid);

        // when + then
        if (expectedValid) {
            assertDoesNotThrow(() ->
                    paymentRequestValidator.validateCurrencyAndIban(paymentRequest)
            );
        } else {
            PaymentRequestValidatorException thrown = assertThrows(
                    PaymentRequestValidatorException.class,
                    () -> paymentRequestValidator.validateCurrencyAndIban(paymentRequest)
            );
            assertThat(thrown.getErrors())
                    .singleElement()
                    .satisfies(error ->
                            assertThat(error).isEqualTo(PaymentValidationError.UNSUPPORTED_CURRENCY)
                    );
        }
    }


    private static Stream<Arguments> validateIbanTestSource() {
        return Stream.of(
                Arguments.of(null, false),
                Arguments.of("", false),
                Arguments.of("INVALID_IBAN", false),
                Arguments.of("PL93109024023152899461927776", true),
                Arguments.of("PL93109024023152899461927777", false)
        );
    }

    private CreatePaymentRequest getPaymentRequestProvideDebtorIban(String debtorIban) {
        return CreatePaymentRequest.builder()
                .amount(VALID_AMOUNT)
                .currency(CURRENCY_PLN)
                .debtorRequest(getDebtor(debtorIban))
                .creditorRequest(CREDITOR_REQUEST)
                .endToEndId(END_TO_END_ID)
                .build();
    }

    private CreatePaymentRequest getPaymentRequestProvideCreditorIban(String creditorIban) {
        return CreatePaymentRequest.builder()
                .amount(VALID_AMOUNT)
                .currency(CURRENCY_PLN)
                .debtorRequest(DEBTOR_REQUEST)
                .creditorRequest(getCreditor(creditorIban))
                .endToEndId(END_TO_END_ID)
                .build();
    }

    private static Stream<Arguments> validateCurrencySource() {
        return Stream.of(
                Arguments.of("AED", true),
                Arguments.of("EUR", true),
                Arguments.of("ZWG", true),
                Arguments.of("XXX", false),
                Arguments.of("XYZ", false),
                Arguments.of("ABC", false),
                Arguments.of("E_U", false),
                Arguments.of("XDR", false)
        );
    }

    private CreatePaymentRequest getPaymentRequestProvideCurrency(String currency) {
        return CreatePaymentRequest.builder()
                .amount(VALID_AMOUNT)
                .currency(currency)
                .debtorRequest(DEBTOR_REQUEST)
                .creditorRequest(CREDITOR_REQUEST)
                .endToEndId(END_TO_END_ID)
                .build();
    }

    private DebtorRequest getDebtor(String debtorIban) {
        return new DebtorRequest(DEBTOR_NAME, debtorIban);
    }

    private CreditorRequest getCreditor(String creditorIban) {
        return new CreditorRequest(CREDITOR_NAME, creditorIban);
    }
}