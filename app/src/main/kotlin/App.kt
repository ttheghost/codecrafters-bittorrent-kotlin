import com.google.gson.Gson;
import java.util.Objects

// import com.dampcake.bencode.Bencode; - available if you need it!

val gson = Gson()

fun main(args: Array<String>) {
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    System.err.println("Logs from your program will appear here!")

    val command = args[0]
    when (command) {
        "decode" -> {
            val bencodedValue = args[1]
            val decoded = decodeBencode(bencodedValue)
            println(gson.toJson(decoded))
            return
        }
        else -> println("Unknown command $command")
    }
}

/**
 * Decode bencode
 * @throws IllegalArgumentException
 */
fun decodeBencode(bencodedString: String): Object {
    if (bencodedString.isEmpty()) return "" as Object
    return when {
        Character.isDigit(bencodedString[0]) -> {
            val colonIndex = bencodedString.indexOfFirst { it == ':' }
            require(colonIndex != -1) { "Invalid bencoded string" }
            val length = bencodedString.substring(0, colonIndex).toInt()
            bencodedString.substring(colonIndex + 1, colonIndex + 1 + length) as Object
        }
        bencodedString.startsWith('i') && bencodedString.endsWith('e') -> {
            bencodedString.substring(1, bencodedString.length - 1).toLong() as Object
        }
        else -> TODO("Only strings and Ints are supported at the moment")
    }
}
