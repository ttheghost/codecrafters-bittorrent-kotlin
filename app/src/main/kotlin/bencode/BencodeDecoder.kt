package bencode

fun decodeBencode(input: String): BencodeValue {
    val reader = BencodeReader(input.encodeToByteArray())
    return decodeValue(reader)
}

fun decodeBencode(input: ByteArray): BencodeValue {
    val reader = BencodeReader(input)
    return decodeValue(reader)
}

private fun decodeValue(reader: BencodeReader): BencodeValue {
    val c = reader.peek().toInt().toChar()
    return when(c) {
        'i' -> decodeInt(reader)
        'l' -> decodeList(reader)
        'd' -> decodeDict(reader)
        else -> {
            if (c.isDigit()) decodeString(reader)
            else error("Invalid bencode at $c")
        }
    }
}

private fun decodeInt(reader: BencodeReader): BencodeValue.BLong {
    reader.expectChar('i'.code.toByte())
    val bytes = reader.readUntil('e'.code.toByte())
    return BencodeValue.BLong(bytes.decodeToString().toLong())
}

private fun decodeString(reader: BencodeReader): BencodeValue.BString {
    val size = reader.readUntil(':'.code.toByte()).decodeToString().toInt()
    return BencodeValue.BString(ByteString(reader.read(size)))
}

private fun decodeList(reader: BencodeReader): BencodeValue.BList {
    reader.expectChar('l'.code.toByte())
    val list = mutableListOf<BencodeValue>()
    while (reader.peek() != 'e'.code.toByte()) {
        list.add(decodeValue(reader))
    }
    reader.expectChar('e'.code.toByte())
    return BencodeValue.BList(list)
}

private fun decodeDict(reader: BencodeReader): BencodeValue.BDict {
    reader.expectChar('d'.code.toByte())
    val items = mutableListOf<Pair<ByteString, BencodeValue>>()
    var lastKey: ByteString? = null

    while (reader.peek() != 'e'.code.toByte()) {
        val key = decodeString(reader).value

        if (lastKey != null && key <= lastKey) {
            error("Dictionary keys not in lexicographical order")
        }
        lastKey = key

        val value = decodeValue(reader)
        items.add(key to value)
    }

    reader.expectChar('e'.code.toByte())
    return BencodeValue.BDict(items)
}