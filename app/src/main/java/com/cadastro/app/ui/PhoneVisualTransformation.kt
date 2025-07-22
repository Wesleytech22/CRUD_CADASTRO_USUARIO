package com.cadastro.app.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * VisualTransformation para formatar números de telefone no padrão (XX) XXXXX-XXXX.
 * Permite apenas dígitos e limita o tamanho total.
 */
class PhoneVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        // Remove quaisquer caracteres que não sejam dígitos do texto original.
        val trimmedDigits = text.text.filter { it.isDigit() }

        // Limita o número de dígitos para o máximo que a máscara pode acomodar (11 dígitos).
        val filteredText = trimmedDigits.take(11)

        val formatted = StringBuilder()
        // Aplica a máscara: (DD) NNNNN-NNNN
        filteredText.forEachIndexed { index, char ->
            when (index) {
                0 -> formatted.append("(") // Abre parêntese no primeiro dígito
                2 -> formatted.append(") ") // Fecha parêntese e adiciona espaço após o DDD
                7 -> formatted.append("-") // Adiciona hífen após o 5º dígito do número
            }
            formatted.append(char)
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                // Mapeia o offset do texto original para o texto transformado,
                // considerando os caracteres adicionados pela máscara.
                return when {
                    offset <= 1 -> offset + 1 // Para '('
                    offset <= 2 -> offset + 2 // Para ')' e o primeiro espaço
                    offset <= 6 -> offset + 3 // Para o segundo espaço e '-'
                    offset <= 11 -> offset + 4 // Para o '-' e o espaço após o 5º dígito
                    else -> 15 // Posição máxima da string formatada (se o offset original for maior que 11)
                }.coerceAtMost(formatted.length) // Garante que o offset não exceda o comprimento da string formatada
            }

            override fun transformedToOriginal(offset: Int): Int {
                // Mapeia o offset do texto transformado de volta para o texto original,
                // removendo os caracteres da máscara.
                return when {
                    offset <= 2 -> offset - 1 // Para '('
                    offset <= 5 -> offset - 2 // Para ')' e o primeiro espaço
                    offset <= 9 -> offset - 3 // Para o segundo espaço e '-'
                    offset <= 14 -> offset - 4 // Para o '-'
                    else -> 11 // Posição máxima da string original (se o offset transformado for maior que 14)
                }.coerceAtLeast(0) // Garante que o offset não seja negativo
                    .coerceAtMost(trimmedDigits.length) // Garante que o offset não exceda o comprimento da string original
            }
        }
        return TransformedText(AnnotatedString(formatted.toString()), offsetMapping)
    }
}