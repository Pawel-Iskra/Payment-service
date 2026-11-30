package priv.home.paymentservice.payment.api.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class CreatePaymentRequestTest {

    private static final String PAYMENT_ID_END_TO_END = "E2E-20261127-0001";
    private static final String DEBTOR_IBAN = "DE89370400440532013000";
    private static final String CREDITOR_IBAN = "DE44500105175407324931";
    private static final String DEBTOR_NAME = "Debtor Name";
    private static final String CREDITOR_NAME = "Creditor Name";
    private static final DebtorRequest DEBTOR_REQUEST = new DebtorRequest(DEBTOR_NAME, DEBTOR_IBAN);
    private static final CreditorRequest CREDITOR_REQUEST = new CreditorRequest(CREDITOR_NAME, CREDITOR_IBAN);
    private static final String CURRENCY_IS_REQUIRED = "Currency is required";
    private static final String CURRENCY_MUST_RESPECT_PATTERN = "Currency code must consist of exactly 3 uppercase letters";
    private static final String AMOUNT_IS_REQUIRED = "Amount is required";
    private static final String AMOUNT_MUST_BE_GREATER_THAN_ZERO = "Amount must be greater than 0";
    private static final String AMOUNT_MUST_NOT_EXCEED = "Amount must not exceed 9999999999.99";
    private static final String AMOUNT_MUST_HAVE_AT_MOST_DEC_PLACES = "Amount must have at most 2 decimal places";
    private static final String END_TO_END_ID_IS_REQUIRED = "EndToEndId is required";
    private static final String END_TO_END_ID_LENGTH_VIOLATION = "EndToEndId length must be between 1 and 35";
    private static final String DEBTOR_NAME_IS_REQUIRED = "Debtor name is required";
    private static final String DEBTOR_IBAN_IS_REQUIRED = "DebtorIBAN is required";
    private static final String CREDITOR_IBAN_IS_REQUIRED = "CreditorIBAN is required";
    private static final String CREDITOR_NAME_IS_REQUIRED = "Creditor name is required";
    private static final String NAME_LENGTH_VIOLATION = "Name length must be between 1 and 140";
    private static final String IBAN_MUST_MATCH_PATTERN = "IBAN number must match pattern of IBAN2007Identifier";
    private static final RandomStringUtils RANDOM_STRING_UTILS = RandomStringUtils.secure();


    private Validator validator;
    private ValidatorFactory validatorFactory;

    @BeforeEach
    void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterEach
    void tearDown() {
        validatorFactory.close();
    }


    @ParameterizedTest
    @MethodSource("invalidAmounts")
    public void shouldReturnViolationWhenAmountIsNotValid(BigDecimal amount, List<String> expectedMessages) {
        // given
        CreatePaymentRequest paymentRequest = getValidCreatePaymentRequestBuilder()
                .amount(amount)
                .build();

        // when
        Set<ConstraintViolation<CreatePaymentRequest>> violations = validator.validate(paymentRequest);

        // then
        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .containsOnly("amount");
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .containsExactlyInAnyOrderElementsOf(expectedMessages);
    }

    @ParameterizedTest
    @MethodSource("validAmounts")
    public void shouldReturnNoViolationWhenAmountIsValid(BigDecimal amount) {
        // given
        CreatePaymentRequest paymentRequest = getValidCreatePaymentRequestBuilder()
                .amount(amount)
                .build();

        // when
        Set<ConstraintViolation<CreatePaymentRequest>> violations = validator.validate(paymentRequest);

        // then
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("invalidCurrencies")
    public void shouldReturnViolationWhenCurrencyIsNotCorrect(String currency, String expectedMessage) {
        // given
        CreatePaymentRequest paymentRequest = getValidCreatePaymentRequestBuilder()
                .currency(currency)
                .build();

        // when
        Set<ConstraintViolation<CreatePaymentRequest>> violations = validator.validate(paymentRequest);

        // then
        assertThat(violations)
                .singleElement()
                .satisfies(violation -> {
                    assertThat(violation.getPropertyPath().toString()).isEqualTo("currency");
                    assertThat(violation.getMessage()).isEqualTo(expectedMessage);
                });
    }

    @ParameterizedTest
    @ValueSource(strings = {"PLN", "USD", "EUR", "GBP", "CHF", "JPY", "CAD", "AUD"})
    public void shouldReturnNoViolationWhenCurrencyIsValid(String currency) {
        // given
        CreatePaymentRequest paymentRequest = getValidCreatePaymentRequestBuilder()
                .currency(currency)
                .build();

        // when
        Set<ConstraintViolation<CreatePaymentRequest>> violations = validator.validate(paymentRequest);

        // then
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("invalidEndToEndIds")
    public void shouldReturnViolationWhenEndToEndIdIsNotCorrect(String endToEndId, List<String> expectedMessages) {
        // given
        CreatePaymentRequest paymentRequest = getValidCreatePaymentRequestBuilder()
                .endToEndId(endToEndId)
                .build();

        // when
        Set<ConstraintViolation<CreatePaymentRequest>> violations = validator.validate(paymentRequest);

        // then
        assertThat(violations)
                .extracting(v -> v.getPropertyPath().toString())
                .containsOnly("endToEndId");
        assertThat(violations)
                .extracting(ConstraintViolation::getMessage)
                .containsExactlyInAnyOrderElementsOf(expectedMessages);
    }

    @ParameterizedTest
    @ValueSource(strings = {"E2E-20261127-0001", "E2E-01", "1", "E2E-20261127-0001-0001-12:45:00.000"})
    public void shouldReturnNoViolationWhenEndToEndIdIsValid(String endToEndId) {
        // given
        CreatePaymentRequest paymentRequest = getValidCreatePaymentRequestBuilder()
                .endToEndId(endToEndId)
                .build();

        // when
        Set<ConstraintViolation<CreatePaymentRequest>> violations = validator.validate(paymentRequest);

        // then
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("invalidDebtorRequest")
    public void shouldReturnViolationWhenDebtorRequestIsNotCorrect(DebtorRequest debtorRequest, String expectedMessage) {
        // given
        CreatePaymentRequest paymentRequest = getValidCreatePaymentRequestBuilder()
                .debtorRequest(debtorRequest)
                .build();

        // when
        Set<ConstraintViolation<CreatePaymentRequest>> violations = validator.validate(paymentRequest);

        // then
        assertThat(violations)
                .singleElement()
                .satisfies(violation -> {
                    assertThat(violation.getPropertyPath().toString()).contains("debtorRequest");
                    assertThat(violation.getMessage()).isEqualTo(expectedMessage);
                });
    }

    @ParameterizedTest
    @MethodSource("validDebtorRequest")
    public void shouldReturnNoViolationWhenDebtorRequestIsCorrect(DebtorRequest debtorRequest) {
        // given
        CreatePaymentRequest paymentRequest = getValidCreatePaymentRequestBuilder()
                .debtorRequest(debtorRequest)
                .build();

        // when
        Set<ConstraintViolation<CreatePaymentRequest>> violations = validator.validate(paymentRequest);

        // then
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest
    @MethodSource("invalidCreditorRequest")
    public void shouldReturnViolationWhenCreditorRequestIsNotCorrect(CreditorRequest creditorRequest, String expectedMessage) {
        // given
        CreatePaymentRequest paymentRequest = getValidCreatePaymentRequestBuilder()
                .creditorRequest(creditorRequest)
                .build();

        // when
        Set<ConstraintViolation<CreatePaymentRequest>> violations = validator.validate(paymentRequest);

        // then
        assertThat(violations)
                .singleElement()
                .satisfies(violation -> {
                    assertThat(violation.getPropertyPath().toString()).contains("creditorRequest");
                    assertThat(violation.getMessage()).isEqualTo(expectedMessage);
                });
    }

    @ParameterizedTest
    @MethodSource("validCreditorRequest")
    public void shouldReturnNoViolationWhenCreditorRequestIsCorrect(CreditorRequest creditorRequest) {
        // given
        CreatePaymentRequest paymentRequest = getValidCreatePaymentRequestBuilder()
                .creditorRequest(creditorRequest)
                .build();

        // when
        Set<ConstraintViolation<CreatePaymentRequest>> violations = validator.validate(paymentRequest);

        // then
        assertThat(violations).isEmpty();
    }


    private static Stream<Arguments> invalidAmounts() {
        return Stream.of(
                Arguments.of(null, List.of(AMOUNT_IS_REQUIRED)),
                Arguments.of(new BigDecimal("0.0"), List.of(AMOUNT_MUST_BE_GREATER_THAN_ZERO)),
                Arguments.of(new BigDecimal("-19"), List.of(AMOUNT_MUST_BE_GREATER_THAN_ZERO)),
                Arguments.of(new BigDecimal("-19.999"),
                        List.of(AMOUNT_MUST_BE_GREATER_THAN_ZERO, AMOUNT_MUST_HAVE_AT_MOST_DEC_PLACES)),
                Arguments.of(new BigDecimal("123.456"), List.of(AMOUNT_MUST_HAVE_AT_MOST_DEC_PLACES)),
                Arguments.of(new BigDecimal("112233445566.00"), List.of(AMOUNT_MUST_NOT_EXCEED)),
                Arguments.of(new BigDecimal("112233445566.123456"),
                        List.of(AMOUNT_MUST_NOT_EXCEED, AMOUNT_MUST_HAVE_AT_MOST_DEC_PLACES)));
    }

    private static Stream<Arguments> validAmounts() {
        return Stream.of(
                Arguments.of(new BigDecimal("0.01")),
                Arguments.of(new BigDecimal("0.99")),
                Arguments.of(new BigDecimal("100")),
                Arguments.of(new BigDecimal("9999999999.00")),
                Arguments.of(new BigDecimal("9999999999.99")));
    }

    private static Stream<Arguments> invalidCurrencies() {
        return Stream.of(
                Arguments.of(null, CURRENCY_IS_REQUIRED),
                Arguments.of("", CURRENCY_MUST_RESPECT_PATTERN),
                Arguments.of(" ", CURRENCY_MUST_RESPECT_PATTERN),
                Arguments.of("E", CURRENCY_MUST_RESPECT_PATTERN),
                Arguments.of("EU", CURRENCY_MUST_RESPECT_PATTERN),
                Arguments.of("EU ", CURRENCY_MUST_RESPECT_PATTERN),
                Arguments.of("USDD", CURRENCY_MUST_RESPECT_PATTERN),
                Arguments.of("usd", CURRENCY_MUST_RESPECT_PATTERN),
                Arguments.of("U$D", CURRENCY_MUST_RESPECT_PATTERN),
                Arguments.of("E_R", CURRENCY_MUST_RESPECT_PATTERN));
    }

    private static Stream<Arguments> invalidEndToEndIds() {
        return Stream.of(
                Arguments.of(null, List.of(END_TO_END_ID_IS_REQUIRED)),
                Arguments.of("", List.of(END_TO_END_ID_IS_REQUIRED, END_TO_END_ID_LENGTH_VIOLATION)),
                Arguments.of(" ", List.of(END_TO_END_ID_IS_REQUIRED)),
                Arguments.of("   ", List.of(END_TO_END_ID_IS_REQUIRED)),
                Arguments.of("E2E-20261127-0001-0001-000001-000001", List.of(END_TO_END_ID_LENGTH_VIOLATION)));
    }

    private static Stream<Arguments> invalidDebtorRequest() {
        return Stream.of(
                Arguments.of(new DebtorRequest(null, DEBTOR_IBAN), DEBTOR_NAME_IS_REQUIRED),
                Arguments.of(new DebtorRequest("", DEBTOR_IBAN), NAME_LENGTH_VIOLATION),
                Arguments.of(new DebtorRequest(RANDOM_STRING_UTILS.nextAlphanumeric(141), DEBTOR_IBAN), NAME_LENGTH_VIOLATION),
                Arguments.of(new DebtorRequest(DEBTOR_NAME, null), DEBTOR_IBAN_IS_REQUIRED),
                Arguments.of(new DebtorRequest(DEBTOR_NAME, ""), IBAN_MUST_MATCH_PATTERN),
                Arguments.of(new DebtorRequest(DEBTOR_NAME, "89DE370400440532013000"), IBAN_MUST_MATCH_PATTERN),
                Arguments.of(new DebtorRequest(DEBTOR_NAME, "DE-89370400440532013000"), IBAN_MUST_MATCH_PATTERN),
                Arguments.of(new DebtorRequest(DEBTOR_NAME, "DE89370400440532013000$"), IBAN_MUST_MATCH_PATTERN),
                Arguments.of(new DebtorRequest(DEBTOR_NAME, RANDOM_STRING_UTILS.nextAlphanumeric(35)), IBAN_MUST_MATCH_PATTERN));
    }

    private static Stream<Arguments> validDebtorRequest() {
        return Stream.of(
                Arguments.of(new DebtorRequest(DEBTOR_NAME, DEBTOR_IBAN)),
                Arguments.of(new DebtorRequest("J P 2", DEBTOR_IBAN)),
                Arguments.of(new DebtorRequest("Mark Paul Mackintosh Junior", DEBTOR_IBAN)),
                Arguments.of(new DebtorRequest(RANDOM_STRING_UTILS.nextAlphanumeric(140), DEBTOR_IBAN)),
                Arguments.of(new DebtorRequest(DEBTOR_NAME, "GB82WEST12345698765432")),
                Arguments.of(new DebtorRequest(DEBTOR_NAME, "PL61109010140000071219812874")),
                Arguments.of(new DebtorRequest(DEBTOR_NAME, "DE89370400440532013000")));
    }

    private static Stream<Arguments> invalidCreditorRequest() {
        return Stream.of(
                Arguments.of(new CreditorRequest(null, CREDITOR_IBAN), CREDITOR_NAME_IS_REQUIRED),
                Arguments.of(new CreditorRequest(CREDITOR_NAME, null), CREDITOR_IBAN_IS_REQUIRED),
                Arguments.of(new CreditorRequest("", CREDITOR_IBAN), NAME_LENGTH_VIOLATION),
                Arguments.of(new CreditorRequest(RANDOM_STRING_UTILS.nextAlphanumeric(141), CREDITOR_IBAN), NAME_LENGTH_VIOLATION),
                Arguments.of(new CreditorRequest(CREDITOR_NAME, ""), IBAN_MUST_MATCH_PATTERN),
                Arguments.of(new CreditorRequest(CREDITOR_NAME, "89DE370400440532013000"), IBAN_MUST_MATCH_PATTERN),
                Arguments.of(new CreditorRequest(CREDITOR_NAME, "DE-89370400440532013000"), IBAN_MUST_MATCH_PATTERN),
                Arguments.of(new CreditorRequest(CREDITOR_NAME, "DE89370400440532013000$"), IBAN_MUST_MATCH_PATTERN),
                Arguments.of(new CreditorRequest(CREDITOR_NAME, RANDOM_STRING_UTILS.nextAlphanumeric(35)), IBAN_MUST_MATCH_PATTERN));
    }

    private static Stream<Arguments> validCreditorRequest() {
        return Stream.of(
                Arguments.of(new CreditorRequest(CREDITOR_NAME, CREDITOR_IBAN)),
                Arguments.of(new CreditorRequest("J P 2", CREDITOR_IBAN)),
                Arguments.of(new CreditorRequest("Mark Paul Mackintosh Junior", CREDITOR_IBAN)),
                Arguments.of(new CreditorRequest(RANDOM_STRING_UTILS.nextAlphanumeric(140), CREDITOR_IBAN)),
                Arguments.of(new CreditorRequest(CREDITOR_NAME, "GB82WEST12345698765432")),
                Arguments.of(new CreditorRequest(CREDITOR_NAME, "PL61109010140000071219812874")),
                Arguments.of(new CreditorRequest(CREDITOR_NAME, "DE89370400440532013000")));
    }

    private CreatePaymentRequest.CreatePaymentRequestBuilder getValidCreatePaymentRequestBuilder() {
        return CreatePaymentRequest.builder()
                .amount(new BigDecimal("1234.56"))
                .currency("USD")
                .endToEndId(PAYMENT_ID_END_TO_END)
                .debtorRequest(DEBTOR_REQUEST)
                .creditorRequest(CREDITOR_REQUEST);
    }
}