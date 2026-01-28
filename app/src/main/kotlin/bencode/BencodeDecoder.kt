package bencode

fun decodeBencode(input: String): BencodeValue {
    val reader = BencodeReader(input)
    return decodeValue(reader)
}

private fun decodeValue(reader: BencodeReader): BencodeValue {
    val c = reader.peek()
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
    reader.expectChar('i')
    val buff = reader.readUntil('e')
    return BencodeValue.BLong(buff.toLong())
}

private fun decodeString(reader: BencodeReader): BencodeValue.BString {
    val size = reader.readUntil(':').toInt()
    return BencodeValue.BString(ByteString(reader.read(size).encodeToByteArray()))
}

private fun decodeList(reader: BencodeReader): BencodeValue.BList {
    reader.expectChar('l')
    val list = mutableListOf<BencodeValue>()
    while (reader.peek() != 'e') {
        list.add(decodeValue(reader))
    }
    reader.expectChar('e')
    return BencodeValue.BList(list)
}

private fun decodeDict(reader: BencodeReader): BencodeValue.BDict {
    reader.expectChar('d')
    val items = mutableListOf<Pair<ByteString, BencodeValue>>()
    var lastKey: ByteString? = null

    while (reader.peek() != 'e') {
        val key = decodeString(reader).value

        if (lastKey != null && key <= lastKey) {
            error("Dictionary keys not in lexicographical order")
        }
        lastKey = key

        val value = decodeValue(reader)
        items.add(key to value)
    }

    reader.expectChar('e')
    return BencodeValue.BDict(items)
}