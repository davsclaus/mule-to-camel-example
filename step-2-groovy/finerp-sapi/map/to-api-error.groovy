// Error type to HTTP status, public code and message. The cause is only told for 4xx.
def catalog = [
    'FINERP:REJECTED'              : [422, 'REJECTED_BY_ERP', 'O ERP rejeitou o título'],
    'FINERP:AUTH_FAILED'           : [502, 'UPSTREAM_AUTH_FAILED', 'Falha de integração com o ERP'],
    'MULE:RETRY_EXHAUSTED'         : [503, 'UPSTREAM_UNAVAILABLE', 'ERP indisponível; tente novamente'],
]
def (status, code, message) = catalog[variable.errorType] ?: [500, 'INTERNAL_ERROR', 'Erro inesperado']

def error = [code: code, message: message, correlationId: header['X-Correlation-ID'] ?: exchange.exchangeId]
if (status < 500 && exception?.message) error.details = [exception.message]

result = groovy.json.JsonOutput.toJson([status: status, body: error])
