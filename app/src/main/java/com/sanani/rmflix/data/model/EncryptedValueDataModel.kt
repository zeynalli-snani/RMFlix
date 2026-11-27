package com.sanani.rmflix.data.model

// aes gcm output, the iv is needed again to decrypt
class EncryptedValueDataModel(
    val ciphertext: ByteArray,
    val iv: ByteArray,
)
