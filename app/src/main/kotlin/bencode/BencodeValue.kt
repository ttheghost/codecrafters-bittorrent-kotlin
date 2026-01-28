package bencode

import bencode.BencodeValue.BString
import kotlin.text.decodeToString

@JvmInline
value class ByteString(val bytes: ByteArray) : Comparable<ByteString> {
    override fun compareTo(other: ByteString): Int = bytes.compareLex(other.bytes)

    override fun toString(): String = bytes.decodeToString()
}

fun ByteArray.compareLex(other: ByteArray): Int {
    val len = minOf(size, other.size)
    for (i in 0 until len) {
        val a = this[i].toInt() and 0xff
        val b = other[i].toInt() and 0xff
        if (a != b) return a - b
    }
    return size - other.size
}

sealed class BencodeValue {
    data class BLong(val value: Long) : BencodeValue()
    data class BString(val value: ByteString) : BencodeValue()
    data class BList(val values: List<BencodeValue>) : BencodeValue()
    data class BDict(val values: List<Pair<ByteString, BencodeValue>>) : BencodeValue()
}

fun BencodeValue.toRaw(): Any = when(this) {
    is BencodeValue.BString -> value.toString()
    is BencodeValue.BLong -> value
    is BencodeValue.BList -> values.map { it.toRaw() }
    is BencodeValue.BDict -> values.associate { (key, value) ->
        key.toString() to value.toRaw()
    }
}