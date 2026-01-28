package bencode

sealed class BencodeValue {
    data class BLong(val value: Long) : BencodeValue()
    data class BString(val value: String) : BencodeValue()
    data class BList(val values: List<BencodeValue>) : BencodeValue()
    data class BDict(val values: Map<String, BencodeValue>) : BencodeValue()
}

fun BencodeValue.toRaw(): Any = when(this) {
    is BencodeValue.BString -> value
    is BencodeValue.BLong -> value
    is BencodeValue.BList -> values.map { it.toRaw() }
    is BencodeValue.BDict -> values.mapValues { it.value.toRaw() }
}