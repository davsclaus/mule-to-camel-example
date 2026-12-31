import java.math.RoundingMode

def method = [kind: body.paymentMethod.type.toLowerCase()]
if (body.paymentMethod.token != null) method.card_token = body.paymentMethod.token

result = groovy.json.JsonOutput.toJson([
    amount_minor        : (body.amount.value.toString().toBigDecimal() * 100).setScale(0, RoundingMode.HALF_UP).toBigInteger(),
    currency            : body.amount.currency,
    merchant_reference  : body.reference,
    customer            : [external_id: body.customer.id, name: body.customer.name, email: body.customer.email],
    payment_method      : method,
    statement_descriptor: body.description.trim().toUpperCase().take(22)
])
