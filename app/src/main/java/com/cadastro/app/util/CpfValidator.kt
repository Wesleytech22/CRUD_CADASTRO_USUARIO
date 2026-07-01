package com.cadastro.app.util

/**
 * Valida um CPF verificando o formato (11 dígitos), rejeitando sequências
 * de dígitos repetidos (ex: 000.000.000-00) e checando os dois dígitos
 * verificadores conforme o algoritmo oficial da Receita Federal.
 */
fun isValidCpf(cpf: String): Boolean {
    val digits = cpf.filter { it.isDigit() }

    if (digits.length != 11) return false
    if (digits.all { it == digits[0] }) return false

    val numbers = digits.map { it - '0' }

    fun calcCheckDigit(count: Int): Int {
        var sum = 0
        for (i in 0 until count) {
            sum += numbers[i] * (count + 1 - i)
        }
        val remainder = sum % 11
        return if (remainder < 2) 0 else 11 - remainder
    }

    val firstCheckDigit = calcCheckDigit(9)
    if (firstCheckDigit != numbers[9]) return false

    val secondCheckDigit = calcCheckDigit(10)
    if (secondCheckDigit != numbers[10]) return false

    return true
}
