package polito.wa2.paymentservice.paypal

import com.paypal.sdk.PaypalServerSdkClient
import com.paypal.sdk.models.*
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.ApplicationContext
import org.springframework.stereotype.Service
import polito.wa2.paymentservice.dto.PayDTO
import java.math.BigDecimal
import java.util.Locale
import org.slf4j.LoggerFactory
import polito.wa2.paymentservice.controllers.PayPalException
import java.time.LocalDateTime


@Service
class PayPalService(
    private val payPalClient: PaypalServerSdkClient,
    @Value("\${paypal.currency}") private val currency: String,
    @Value("\${paypal.return-url}") private val returnUrl: String,
    @Value("\${paypal.cancel-url}") private val cancelUrl: String,
    private val applicationContext: ApplicationContext,
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    fun createOrder(
        amount: BigDecimal,
        carModel: String,
        currency: String,
        payInfo: PayDTO
    ) : Order {
        val orderRequest = OrderRequest().apply {
            intent = CheckoutPaymentIntent.CAPTURE
        }

        val item = Item().apply {
            name = carModel
            description = "Reservation from ${payInfo.startDate} to ${payInfo.endDate}"
            unitAmount = Money().apply {
                currencyCode = currency
                value = String.format(Locale.US, "%.2f", amount)
            }
            quantity = "1" // oppure un campo di payInfo se dinamico
        }

        val amount = AmountWithBreakdown().apply {
            currencyCode = currency
            value = String.format(Locale.US, "%.2f", amount)
            breakdown = AmountBreakdown().apply {
                itemTotal = Money().apply {
                    currencyCode = currency
                    value = String.format(Locale.US, "%.2f", amount)
                }
            }
        }

        val purchaseUnitRequest = PurchaseUnitRequest().apply {
            this.items = listOf(item)
            this.amount = amount
        }

        orderRequest.purchaseUnits = listOf(purchaseUnitRequest)
        val applicationContext = OrderApplicationContext()
        applicationContext.returnUrl = returnUrl
        applicationContext.cancelUrl = cancelUrl

        orderRequest.applicationContext = applicationContext

        val createOrderInput = CreateOrderInput()

        createOrderInput.body = orderRequest

        try {
            logger.info("Sending order to PayPal API")
            val response = payPalClient.ordersController.createOrder(createOrderInput)
            val order = response.result
            logger.info("Order created successfully using PayPal API")
            return order;
        }catch (e: Exception){
            logger.error("Error trying to create an order with PayPal. Message: ${e.message}")
            throw PayPalException("Error trying to create an order with PayPal.")
        }
    }

    fun captureOrder(token: String,payerId: String): Order {
        logger.info("Capture order for PayPal")
        val paymentSource = OrderCaptureRequestPaymentSource();
        paymentSource.token = Token(token, TokenType.BILLING_AGREEMENT);

        val captureOrderRequest = OrderCaptureRequest();
        captureOrderRequest.paymentSource = paymentSource;

        val captureOrderInput = CaptureOrderInput();
        captureOrderInput.body = captureOrderRequest;
        captureOrderInput.id = token;

        try {
            val result = payPalClient.ordersController.captureOrder(captureOrderInput);
            logger.info("Order captured successfully using PayPal API")
            return result.result;
        }
        catch (e: Exception){
            logger.error("Error trying to capture an order with PayPal. Message: ${e.message}")
            throw PayPalException("Error trying to capture an order with PayPal.")
        }
    }
}

