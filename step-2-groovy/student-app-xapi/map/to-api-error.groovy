// Error type to HTTP status, public code and message. The cause is only told for 4xx.
def catalog = [
    'PROCESS:UNAVAILABLE'          : [503, 'TEMPORARILY_UNAVAILABLE', 'Estamos com instabilidade. Tente de novo em instantes; você não será cobrado duas vezes.'],
    'MULE:RETRY_EXHAUSTED'         : [503, 'TEMPORARILY_UNAVAILABLE', 'Estamos com instabilidade. Tente de novo em instantes; você não será cobrado duas vezes.'],
]
def (status, code, message) = catalog[variable.errorType] ?: [500, 'INTERNAL_ERROR', 'Algo deu errado do nosso lado. Tente de novo em instantes.']

def error = [code: code, message: message, correlationId: header['X-Correlation-ID'] ?: exchange.exchangeId]
if (status < 500 && exception?.message) error.details = [exception.message]

result = groovy.json.JsonOutput.toJson([status: status, body: error])
