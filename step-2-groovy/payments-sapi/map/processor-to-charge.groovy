// An unknown status fails: better an error than a payment approved by mistake.
def statuses = [authorized: 'APPROVED', captured: 'APPROVED', declined: 'DECLINED', pending: 'PENDING', requires_action: 'PENDING']
def reasons  = [insufficient_funds: 'INSUFFICIENT_FUNDS', expired_card: 'CARD_EXPIRED', fraudulent: 'SUSPECTED_FRAUD']

def status = statuses[body.status]
if (!status) throw new IllegalArgumentException("Status do processador desconhecido: ${body.status}")

def charge = [id: body.payment_id, reference: body.merchant_reference, status: status]
if (status == 'DECLINED') charge.declineReason = reasons[body.decline_code] ?: 'OTHER'
charge.amount = [value: body.amount_minor / 100, currency: body.currency]

result = groovy.json.JsonOutput.toJson(charge)
