// Error type to HTTP status, public code and message. The cause is only told for 4xx.
def catalog = [
    'PAYMENTS:REJECTED'            : [422, 'REJECTED_BY_PROCESSOR', 'O processador rejeitou os dados da cobrança'],
    'MULE:RETRY_EXHAUSTED'         : [503, 'UPSTREAM_UNAVAILABLE', 'Processador indisponível; tente novamente com a mesma Idempotency-Key'],
]
def (status, code, message) = catalog[variable.errorType] ?: [500, 'INTERNAL_ERROR', 'Erro inesperado']

def error = [code: code, message: message, correlationId: header['X-Correlation-ID'] ?: exchange.exchangeId]
if (status < 500 && exception?.message) error.details = [exception.message]

result = groovy.json.JsonOutput.toJson([status: status, body: error])
