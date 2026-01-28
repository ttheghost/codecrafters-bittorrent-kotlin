package bencode

class BencodeReader(private val input: ByteArray) {
    private var pos = 0

    fun peek(): Byte {
        require(pos < input.size) { "Unexpected end of input" }
        return input[pos]
    }

    fun next(): Byte {
        require(pos+1 < input.size) { "Unexpected end of input" }
        return input[pos++]
    }

    fun expectChar(c: Byte) {
        if (peek() == c)
            pos++
        else
            throw IllegalArgumentException("Expected char $c but found ${peek()}")
    }

    fun hasRemaining(): Boolean = pos < input.size

    fun readUntil(d: Byte): ByteArray {
        val start = pos
        while (hasRemaining() && input[pos] != d) pos++
        require(hasRemaining()) { "Delimiter '$d' not found" }
        val result = input.copyOfRange(start, pos)
        pos++
        return result
    }

    fun read(size: Int): ByteArray {
        require(pos + size <= input.size) { "Unexpected end of input" }
        val result = input.copyOfRange(pos, pos + size)
        pos += size
        return result
    }
}