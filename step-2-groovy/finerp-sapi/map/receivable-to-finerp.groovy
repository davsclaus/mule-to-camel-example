// Receivable to the ERP layout: capitals without accents, limited lengths, yyyyMMdd dates, cents on 15 digits.
import java.math.RoundingMode
import java.time.LocalDate
import java.time.format.DateTimeFormatter

def costCenters = [CLASSES: 'CC-AULAS', PRODUCTS: 'CC-PRODUTOS']

def text = { String s, int max ->
    s.trim().toLowerCase().tr('áàâãäéèêëíìîïóòôõöúùûüçñ', 'aaaaaeeeeiiiiooooouuuucn')
        .replaceAll(/\s+/, ' ').toUpperCase().take(max)
}
def date  = { String iso -> LocalDate.parse(iso).format(DateTimeFormatter.BASIC_ISO_DATE) }
def cents = { value -> (value.toString().toBigDecimal() * 100).setScale(0, RoundingMode.HALF_UP).toPlainString().padLeft(15, '0') }

result = groovy.json.JsonOutput.toJson([
    CD_CLIENTE         : body.customer.document,
    NM_CLIENTE         : text(body.customer.name, 40),
    DS_EMAIL           : body.customer.email?.toLowerCase(),
    TP_TITULO          : 'REC',
    VL_TITULO          : cents(body.amount.value),
    DT_EMISSAO         : date(body.issueDate),
    DT_VENCIMENTO      : date(body.dueDate),
    NR_REFERENCIA_EXT  : body.reference,
    CD_CENTRO_CUSTO    : costCenters[body.costCenter],
    DS_HISTORICO       : text(body.description, 50),
    NR_AUTORIZACAO_PGTO: body.paymentReference
])
