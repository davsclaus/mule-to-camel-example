// Error type to HTTP status, public code and message. The cause is only told for 4xx.
def catalog = [
    'STUDIO:NOT_FOUND'             : [404, 'NOT_FOUND', 'Recurso não encontrado no estúdio'],
    'STUDIO:CONFLICT'              : [409, 'CONFLICT', 'O estado atual do recurso não permite a operação'],
    'STUDIO:REJECTED'              : [400, 'REJECTED_BY_STUDIO', 'O estúdio rejeitou a requisição'],
    'MULE:RETRY_EXHAUSTED'         : [503, 'UPSTREAM_UNAVAILABLE', 'Estúdio indisponível; tente novamente'],
]
def (status, code, message) = catalog[variable.errorType] ?: [500, 'INTERNAL_ERROR', 'Erro inesperado']

def error = [code: code, message: message, correlationId: header['X-Correlation-ID'] ?: exchange.exchangeId]
if (status < 500 && exception?.message) error.details = [exception.message]

result = groovy.json.JsonOutput.toJson([status: status, body: error])
