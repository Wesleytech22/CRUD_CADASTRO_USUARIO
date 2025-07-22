//package com.cadastro.app.ui
//
//
//import androidx.compose.ui.text.AnnotatedString
//import androidx.compose.ui.text.input.OffsetMapping
//import androidx.compose.ui.text.input.TransformedText
//import androidx.compose.ui.text.input.VisualTransformation
//
//
//
///**
//
// * VisualTransformation para garantir que o email termine com "@gmail.com" fixo.
//
// * O usuário só pode editar a parte do nome de usuário.
//
// */
//
//class EmailVisualTransformation : VisualTransformation {
//
//    private val fixedDomain = "@gmail.com"
//
//
//
//    override fun filter(text: AnnotatedString): TransformedText {
//
//        val originalText = text.text
//
//
//
//// Encontra a posição do '@' no texto digitado pelo usuário.
//
//// Se o '@' for digitado, ou se o texto já contiver o domínio fixo,
//
//// garantimos que o nome de usuário seja a parte antes do '@' (se existir).
//
//        val usernamePart = if (originalText.contains("@")) {
//
//            originalText.substringBefore("@")
//
//        } else {
//
//            originalText
//
//        }
//
//
//
//// Concatena a parte do nome de usuário com o domínio fixo.
//
//// Isso força o formato e impede a edição da parte do domínio.
//
//        val transformedString = usernamePart + fixedDomain
//
//
//
//        val offsetMapping = object : OffsetMapping {
//
//            override fun originalToTransformed(offset: Int): Int {
//
//// O cursor do texto original é mapeado para o texto transformado.
//
//// Se o offset original estiver além do comprimento do nome de usuário,
//
//// ele é "empurrado" para o final do domínio fixo no texto transformado,
//
//// impedindo que o cursor entre na parte fixa do "@gmail.com".
//
//                val currentUsernameLength = usernamePart.length
//
//                return if (offset > currentUsernameLength) {
//
//                    currentUsernameLength + fixedDomain.length
//
//                } else {
//
//                    offset
//
//                }
//
//            }
//
//
//
//            override fun transformedToOriginal(offset: Int): Int {
//
//// O cursor do texto transformado é mapeado de volta para o texto original.
//
//// Se o cursor estiver na parte fixa do "@gmail.com" no texto transformado,
//
//// ele é "puxado" de volta para o final da parte editável do nome de usuário.
//
//                val currentUsernameLength = usernamePart.length
//
//                return if (offset > currentUsernameLength) {
//
//                    currentUsernameLength
//
//                } else {
//
//                    offset
//
//                }
//
//            }
//
//        }
//
//
//
//        return TransformedText(AnnotatedString(transformedString), offsetMapping)
//
//    }
//
//}