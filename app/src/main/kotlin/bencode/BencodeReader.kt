package bencode

class BencodeReader(private val input: String) {
    private var pos = 0

    fun peek(): Char {
        require(pos < input.length) { "Unexpected end of input at position $pos" }
        return input[pos]
    }

    fun next(): Char {
        require(pos+1 < input.length) { "Unexpected end of input at position $pos" }
        return input[pos++]
    }

    fun expectChar(c: Char) {
        if (peek() == c)
            pos++
        else
            throw IllegalArgumentException("Expected char $c but found ${peek()}")
    }

    fun hasRemaining(): Boolean = pos < input.length

    fun readUntil(d: Char): String {
        val start = pos
        while (hasRemaining() && input[pos] != d) pos++
        require(hasRemaining()) { "Expected '$d' not found" }
        val result = input.substring(start, pos)
        pos++
        return result
    }
    fun read(size: Int): String {
        val start = pos
        require(size + start <= input.length)
        pos += size
        return input.substring(start, start + size)
    }
}