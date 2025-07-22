package com.cadastro.app.ui

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * VisualTransformation para formatar números de CPF (XXX.XXX.XXX-XX) ou RG (XX.XXX.XXX ou XX.XXX.XXX-X).
 *
 * @param isCpf true se a máscara for para CPF, false para RG.
 */
class CpfRgVisualTransformation(private val isCpf: Boolean) : VisualTransformation {

    override fun filter(text: AnnotatedString): TransformedText {
        // Remove quaisquer caracteres que não sejam dígitos do texto original.
        val trimmedDigits = text.text.filter { it.isDigit() }

        val formattedText = if (isCpf) {
            formatCpf(trimmedDigits)
        } else {
            formatRg(trimmedDigits)
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val inputOffset = offset
                var transformedOffset = inputOffset
                // Adiciona os caracteres da máscara ao offset transformado
                if (isCpf) {
                    // Ponto após o 3º dígito
                    if (inputOffset >= 3) transformedOffset++
                    // Ponto após o 6º dígito (original 6, vira 7 por causa do primeiro ponto)
                    if (inputOffset >= 6) transformedOffset++
                    // Hífen após o 9º dígito (original 9, vira 11 por causa dos dois pontos)
                    if (inputOffset >= 9) transformedOffset++
                } else { // RG
                    // Ponto após o 2º dígito
                    if (inputOffset >= 2) transformedOffset++
                    // Ponto após o 5º dígito (original 5, vira 6 por causa do primeiro ponto)
                    if (inputOffset >= 5) transformedOffset++
                    // Hífen após o 8º dígito, apenas se o RG tiver 9 dígitos no total
                    if (inputOffset >= 8 && trimmedDigits.length > 8) transformedOffset++
                }
                // Garante que o offset transformado não exceda o comprimento da string formatada
                return transformedOffset.coerceAtMost(formattedText.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                val inputOffset = offset
                var originalOffset = inputOffset
                // Remove os caracteres da máscara do offset transformado para obter o original
                if (isCpf) {
                    // Remove o hífen
                    if (inputOffset >= 12) originalOffset--
                    // Remove o segundo ponto
                    if (inputOffset >= 8) originalOffset--
                    // Remove o primeiro ponto
                    if (inputOffset >= 4) originalOffset--
                } else { // RG
                    // Remove o hífen (apenas se ele foi adicionado e o offset está na posição)
                    if (inputOffset >= 10 && (inputOffset - 2) >= 8 && trimmedDigits.length > 8) originalOffset-- // Ajuste para 8º dígito original
                    // Remove o segundo ponto
                    if (inputOffset >= 7) originalOffset--
                    // Remove o primeiro ponto
                    if (inputOffset >= 3) originalOffset--
                }
                // Garante que o offset original não seja negativo e não exceda o comprimento da string original
                return originalOffset.coerceAtLeast(0).coerceAtMost(trimmedDigits.length)
            }
        }
        return TransformedText(AnnotatedString(formattedText), offsetMapping)
    }

    /**
     * Formata uma string de dígitos como CPF (XXX.XXX.XXX-XX).
     * Limita a 11 dígitos para formatação.
     */
    private fun formatCpf(digits: String): String {
        val limitedDigits = digits.take(11) // Garante que não processamos mais de 11 dígitos
        val sb = StringBuilder()

        limitedDigits.forEachIndexed { index, char ->
            sb.append(char)
            when (index) {
                2, 5 -> sb.append(".") // Adiciona pontos após o 3º e 6º dígito
                8 -> sb.append("-") // Adiciona hífen após o 9º dígito
            }
        }
        return sb.toString()
    }

    /**
     * Formata uma string de dígitos como RG (XX.XXX.XXX ou XX.XXX.XXX-X).
     * Limita a 9 dígitos para formatação.
     */
    private fun formatRg(digits: String): String {
        val limitedDigits = digits.take(9) // RG pode ter 8 ou 9 dígitos no Brasil
        val sb = StringBuilder()

        limitedDigits.forEachIndexed { index, char ->
            sb.append(char)
            when (index) {
                1, 4 -> sb.append(".") // Pontos após o 2º e 5º dígito
                7 -> if (limitedDigits.length == 9) sb.append("-") // Hífen após o 8º dígito, só se houver o 9º
            }
        }
        return sb.toString()
    }
}