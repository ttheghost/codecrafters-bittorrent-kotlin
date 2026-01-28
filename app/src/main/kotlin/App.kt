import com.google.gson.Gson;
import bencode.decodeBencode
import bencode.toRaw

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
            println(gson.toJson(decoded.toRaw()))
            return
        }
        else -> println("Unknown command $command")
    }
}

/**
 * Decode bencode
 * @throws IllegalArgumentException
 */
//fun decodeBencode(bencodedString: String): Object {
//    if (bencodedString.isEmpty()) return "" as Object
//    return when {
//        Character.isDigit(bencodedString[0]) -> {
//            val colonIndex = bencodedString.indexOfFirst { it == ':' }
//            require(colonIndex != -1) { "Invalid bencoded string" }
//            val length = bencodedString.substring(0, colonIndex).toInt()
//            bencodedString.substring(colonIndex + 1, colonIndex + 1 + length) as Object
//        }
//        bencodedString.startsWith('i') -> {
//            val endIndex = bencodedString.indexOfFirst { it == 'e' }
//            bencodedString.substring(1, endIndex).toLong() as Object
//        }
//        bencodedString.startsWith('l') && bencodedString.endsWith('e') -> {
//            val endIndex = bencodedString.indexOfFirst { it == 'e' }
//            var _list = listOf<Object>()
//            "" as Object
//        }
//        else -> TODO("Only strings and Ints are supported at the moment")
//    }
//}
